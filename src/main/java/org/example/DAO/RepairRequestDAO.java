package org.example.DAO;

import org.example.DatabaseConnection;
import org.example.model.RepairRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepairRequestDAO {

    public void addRepairRequest(RepairRequest r) {
        String sql = "INSERT INTO repair_requests (client_id, area_id, contract_id, submitted_date, priority, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, r.getClientId());
            stmt.setInt(2, r.getAreaId());
            stmt.setInt(3, r.getContractId());
            stmt.setDate(4, Date.valueOf(r.getSubmittedDate()));
            stmt.setString(5, r.getPriority());
            stmt.setString(6, r.getStatus());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRepairRequest(RepairRequest r) {
        String sql = "UPDATE repair_requests SET client_id = ?, area_id = ?, contract_id = ?, submitted_date = ?, priority = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, r.getClientId());
            stmt.setInt(2, r.getAreaId());
            stmt.setInt(3, r.getContractId());
            stmt.setDate(4, Date.valueOf(r.getSubmittedDate()));
            stmt.setString(5, r.getPriority());
            stmt.setString(6, r.getStatus());
            stmt.setInt(7, r.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public RepairRequest getById(int id) {
        String sql = "SELECT * FROM repair_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new RepairRequest(
                            rs.getInt("id"),
                            rs.getInt("client_id"),
                            rs.getInt("area_id"),
                            rs.getInt("contract_id"),
                            rs.getDate("submitted_date").toLocalDate(),
                            rs.getString("priority"),
                            rs.getString("status")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void deleteRepairRequest(int id) {
        String sql = "DELETE FROM repair_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<RepairRequest> getAllRepairRequests() {
        List<RepairRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM repair_requests";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new RepairRequest(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("area_id"),
                        rs.getInt("contract_id"),
                        rs.getDate("submitted_date").toLocalDate(),
                        rs.getString("priority"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
