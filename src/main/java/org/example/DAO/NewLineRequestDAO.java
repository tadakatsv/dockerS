package org.example.DAO;

import org.example.DatabaseConnection;
import org.example.model.NewLineRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NewLineRequestDAO {

    public void addRequest(NewLineRequest request) {
        String sql = "INSERT INTO new_line_requests (client_id, area_id, submitted_date, materials_needed, comment, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, request.getClientId());
            stmt.setInt(2, request.getAreaId());
            stmt.setDate(3, Date.valueOf(request.getSubmittedDate()));
            stmt.setString(4, request.getMaterialsNeeded());
            stmt.setString(5, request.getComment());
            stmt.setString(6, request.getStatus());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRequest(NewLineRequest request) {
        String sql = "UPDATE new_line_requests SET area_id = ?, submitted_date = ?, materials_needed = ?, comment = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, request.getAreaId());
            stmt.setDate(2, Date.valueOf(request.getSubmittedDate()));
            stmt.setString(3, request.getMaterialsNeeded());
            stmt.setString(4, request.getComment());
            stmt.setString(5, request.getStatus());
            stmt.setInt(6, request.getId());

            int rows = stmt.executeUpdate();
            System.out.println("Оновлено рядків: " + rows);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRequest(int id) {
        String sql = "DELETE FROM new_line_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public NewLineRequest getById(int id) {
        String sql = "SELECT * FROM new_line_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new NewLineRequest(
                            rs.getInt("id"),
                            rs.getInt("client_id"),
                            rs.getInt("area_id"),
                            rs.getDate("submitted_date").toLocalDate(),
                            rs.getString("materials_needed"),
                            rs.getString("comment"),
                            rs.getString("status")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<NewLineRequest> getAllRequests() {
        List<NewLineRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM new_line_requests";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                NewLineRequest request = new NewLineRequest(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("area_id"),
                        rs.getDate("submitted_date").toLocalDate(),
                        rs.getString("materials_needed"),
                        rs.getString("comment"),
                        rs.getString("status")
                );
                list.add(request);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
