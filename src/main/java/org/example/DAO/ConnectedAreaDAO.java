package org.example.DAO;

import org.example.model.ConnectedArea;
import org.example.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConnectedAreaDAO {

    public void addArea(ConnectedArea area) {
        String sql = "INSERT INTO connected_areas (name, is_connected) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, area.getName());
            stmt.setBoolean(2, area.isConnected());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public ConnectedArea getById(int id) {
        String sql = "SELECT * FROM connected_areas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new ConnectedArea(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBoolean("is_connected")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public void updateArea(ConnectedArea area) {
        String sql = "UPDATE connected_areas SET name = ?, is_connected = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, area.getName());
            stmt.setBoolean(2, area.isConnected());
            stmt.setInt(3, area.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ConnectedArea> getAllAreas() {
        List<ConnectedArea> areas = new ArrayList<>();
        String sql = "SELECT * FROM connected_areas";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ConnectedArea area = new ConnectedArea(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBoolean("is_connected")
                );
                areas.add(area);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return areas;
    }

    public void deleteArea(int id) {
        String sql = "DELETE FROM connected_areas WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateConnectionStatus(int areaId, boolean connected) {
        String sql = "UPDATE connected_areas SET is_connected = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, connected);
            stmt.setInt(2, areaId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isAreaConnected(int areaId) {
        String sql = "SELECT is_connected FROM connected_areas WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, areaId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("is_connected");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}