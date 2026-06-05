import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.sql.Date;

public class EventService {

    // This service is connected to booking form on index.html
// Handles event booking/creation
public String bookEvent(int userId, String phone, String eventType, String eventDate, double budget) {

    String sql = "INSERT INTO events (user_id, phone, event_type, event_date, budget) VALUES (?, ?, ?, ?, ?)";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, userId);
        pstmt.setString(2, phone);
        pstmt.setString(3, eventType);
        pstmt.setDate(4, java.sql.Date.valueOf(eventDate)); // YYYY-MM-DD
        pstmt.setBigDecimal(5, java.math.BigDecimal.valueOf(budget));

        int affectedRows = pstmt.executeUpdate();
        if (affectedRows > 0) {
            return "{\"status\":\"success\", \"message\":\"Event booked successfully\"}";
        } else {
            return "{\"status\":\"error\", \"message\":\"Booking failed\"}";
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return "{\"status\":\"error\", \"message\":\"Database error: " + e.getMessage() + "\"}";
    } catch (IllegalArgumentException e) {
        return "{\"status\":\"error\", \"message\":\"Invalid date format. Use YYYY-MM-DD\"}";
    }
}
}