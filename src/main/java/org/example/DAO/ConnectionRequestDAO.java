package org.example.DAO;

import org.example.model.ConnectionRequest;
import org.example.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConnectionRequestDAO {

    public void addConnectionRequest(ConnectionRequest r) {
        String sql = "INSERT INTO connection_requests (client_id, area_id, contract_id, request_date, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, r.getClientId());
            stmt.setInt(2, r.getAreaId());
            stmt.setInt(3, r.getContractId());
            stmt.setDate(4, Date.valueOf(r.getRequestDate()));
            stmt.setString(5, r.getStatus());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public ConnectionRequest getById(int id) {
        String sql = "SELECT * FROM connection_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new ConnectionRequest(
                            rs.getInt("id"),
                            rs.getInt("client_id"),
                            rs.getInt("area_id"),
                            rs.getInt("contract_id"),
                            rs.getDate("request_date").toLocalDate(),
                            rs.getString("status")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void updateConnectionRequest(ConnectionRequest r) {
        String sql = "UPDATE connection_requests SET client_id = ?, area_id = ?, contract_id = ?, request_date = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, r.getClientId());
            stmt.setInt(2, r.getAreaId());
            stmt.setInt(3, r.getContractId());
            stmt.setDate(4, Date.valueOf(r.getRequestDate()));
            stmt.setString(5, r.getStatus());
            stmt.setInt(6, r.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteConnectionRequest(int id) {
        String sql = "DELETE FROM connection_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ConnectionRequest> getAllConnectionRequests() {
        List<ConnectionRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM connection_requests";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new ConnectionRequest(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("area_id"),
                        rs.getInt("contract_id"),
                        rs.getDate("request_date").toLocalDate(),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
