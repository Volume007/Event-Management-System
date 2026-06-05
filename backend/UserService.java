import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserService {

    // This backend handles signup.html form
    // Handles user registration logic
    public String signup(String name, String email, String password) {
        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, password); // In a real app, hash this password!

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                return "{\"status\":\"success\", \"message\":\"User registered successfully\"}";
            } else {
                return "{\"status\":\"error\", \"message\":\"Registration failed\"}";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "{\"status\":\"error\", \"message\":\"Database error: " + e.getMessage() + "\"}";
        }
    }

    // This API is called from login.html
    // Handles user authentication
    // Returns user_id if successful, -1 if failed
    public int login(String email, String password) {
        String sql = "SELECT id FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password); // Check hashed password in real app

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            } else {
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}
