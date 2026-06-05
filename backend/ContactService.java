import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ContactService {

    public String saveContactMessage(
            String name,
            String email,
            String subject,
            String message) {
        // DEBUG LOG
        System.out.println("ContactService: Saving message. Subject='" + subject + "'");

        String sql = "INSERT INTO contacts (name, email, subject, message) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, subject); // ✅ subject now mapped
            pstmt.setString(4, message);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                return "{\"status\":\"success\", \"message\":\"Message sent successfully\"}";
            } else {
                return "{\"status\":\"error\", \"message\":\"Failed to send message\"}";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "{\"status\":\"error\", \"message\":\"Database error\"}";
        }
    }
}
