import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MainServer {

    private static final int PORT = 8080;

    // session storage: Token -> UserId
    // In a real app, use Redis or Database
    private static final Map<String, Integer> SESSIONS = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Core endpoints
        server.createContext("/api/signup", new SignupHandler());
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/book", new BookingHandler());
        server.createContext("/api/contact", new ContactHandler());
        server.createContext("/api/logout", new LogoutHandler());

        server.setExecutor(null); // creates a default executor
        System.out.println("Server started on port " + PORT);
        server.start();
    }

    // Connects to UserService for user registration
    // This API is called from signup.html
    static class SignupHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCors(t);
            if ("POST".equals(t.getRequestMethod())) {
                Map<String, String> params = parseBody(t);
                UserService userService = new UserService();
                String response = userService.signup(
                        params.get("name"),
                        params.get("email"),
                        params.get("password"));
                sendResponse(t, response);
            } else {
                sendResponse(t, "{\"status\":\"error\", \"message\":\"Method not allowed\"}");
            }
        }
    }

    // Connects to UserService for login + Creates Session
    // This API is called from login.html
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCors(t);
            if ("POST".equals(t.getRequestMethod())) {
                Map<String, String> params = parseBody(t);
                UserService userService = new UserService();

                // Now returns int userId or -1
                int userId = userService.login(
                        params.get("email"),
                        params.get("password"));

                if (userId != -1) {
                    // Create Session
                    String token = UUID.randomUUID().toString();
                    SESSIONS.put(token, userId);

                    // Return Token to Frontend
                    String response = "{\"status\":\"success\", \"message\":\"Login successful\", \"token\":\"" + token
                            + "\"}";
                    sendResponse(t, response);
                } else {
                    sendResponse(t, "{\"status\":\"error\", \"message\":\"Invalid email or password\"}");
                }
            } else {
                sendResponse(t, "{\"status\":\"error\", \"message\":\"Method not allowed\"}");
            }
        }
    }

    // Helper to validate token and get user ID
    private static int getUserIdFromToken(HttpExchange t) {
        if (t.getRequestHeaders().containsKey("Authorization")) {
            String token = t.getRequestHeaders().getFirst("Authorization");
            if (token != null) {
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
                return SESSIONS.getOrDefault(token, -1);
            }
        }
        return -1;
    }

    // Connects to EventService for booking + Validates Session
    // This backend handles the booking form on index.html
    static class BookingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCors(t);
            if ("POST".equals(t.getRequestMethod())) {

                // AUTH CHECK
                int userId = getUserIdFromToken(t);
                if (userId == -1) {
                    sendResponse(t, "{\"status\":\"error\", \"message\":\"Unauthorized: Please login first\"}");
                    return;
                }

                Map<String, String> params = parseBody(t);
                EventService eventService = new EventService();
                try {
                    double budget = Double.parseDouble(params.getOrDefault("budget", "0"));

                    // Start booking with authenticated userId
                    String response = eventService.bookEvent(
                            userId,
                            params.get("phone"),
                            params.get("event_type"),
                            params.get("event_date"),
                            budget);

                    sendResponse(t, response);
                } catch (NumberFormatException e) {
                    sendResponse(t, "{\"status\":\"error\", \"message\":\"Invalid number format\"}");
                }
            } else {
                sendResponse(t, "{\"status\":\"error\", \"message\":\"Method not allowed\"}");
            }
        }
    }

    // Connects to ContactService for messages
    // This backend handles contact.html
    // Connects to ContactService for messages
    // This backend handles contact.html
    static class ContactHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCors(t);
            if ("POST".equals(t.getRequestMethod())) {
                Map<String, String> params = parseBody(t);

                // Debug log
                System.out.println("DEBUG Contact Params: " + params.keySet());
                System.out.println("DEBUG Subject Value: '" + params.get("subject") + "'");

                ContactService contactService = new ContactService();

                // Safe handling for subject
                String subject = params.getOrDefault("subject", "");
                if (subject == null || "null".equals(subject))
                    subject = "";

                String response = contactService.saveContactMessage(
                        params.get("name"),
                        params.get("email"),
                        params.get("subject"),
                        params.get("message"));
                sendResponse(t, response);
            } else {
                sendResponse(t, "{\"status\":\"error\", \"message\":\"Method not allowed\"}");
            }
        }
    }

    // Log out by invalidating token
    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            handleCors(t);
            if ("POST".equals(t.getRequestMethod())) {
                if (t.getRequestHeaders().containsKey("Authorization")) {
                    String token = t.getRequestHeaders().getFirst("Authorization");
                    if (token != null && token.startsWith("Bearer ")) {
                        token = token.substring(7);
                    }
                    SESSIONS.remove(token);
                }
                sendResponse(t, "{\"status\":\"success\", \"message\":\"Logged out\"}");
            } else {
                sendResponse(t, "{\"status\":\"error\", \"message\":\"Method not allowed\"}");
            }
        }
    }

    // Helper methods
    private static void handleCors(HttpExchange t) throws IOException {
        t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        t.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        t.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
        if ("OPTIONS".equalsIgnoreCase(t.getRequestMethod())) {
            t.sendResponseHeaders(204, -1);
            return;
        }
    }

    private static Map<String, String> parseBody(HttpExchange t) throws IOException {
        InputStream is = t.getRequestBody();
        java.io.ByteArrayOutputStream result = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) != -1) {
            result.write(buffer, 0, length);
        }
        String query = result.toString(StandardCharsets.UTF_8.name());

        // DEBUG RAW BODY
        System.out.println("DEBUG RAW BODY: " + query);

        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty())
            return params;

        String[] pairs = query.trim().split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            if (idx > 0) {
                // Determine logic for decoding + TRIM key
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name()).trim();
                String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name());
                params.put(key, value);
            }
        }
        return params;
    }

    private static void sendResponse(HttpExchange t, String response) throws IOException {
        t.getResponseHeaders().add("Content-Type", "application/json");
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        t.sendResponseHeaders(200, bytes.length);
        OutputStream os = t.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
