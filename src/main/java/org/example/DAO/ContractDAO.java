package org.example.DAO;

import org.example.model.Contract;
import org.example.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContractDAO {

    public void addContract(Contract contract) {
        String sql = "INSERT INTO contracts (client_id, tariff_id, valid_until, is_active) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contract.getClientId());
            stmt.setInt(2, contract.getTariffId());
            stmt.setDate(3, Date.valueOf(contract.getValidUntil()));
            stmt.setBoolean(4, contract.isActive());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateContract(Contract contract) {
        String sql = "UPDATE contracts SET client_id = ?, tariff_id = ?, valid_until = ?, is_active = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contract.getClientId());
            stmt.setInt(2, contract.getTariffId());
            stmt.setDate(3, Date.valueOf(contract.getValidUntil()));
            stmt.setBoolean(4, contract.isActive());
            stmt.setInt(5, contract.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteContract(int id) {
        String sql = "DELETE FROM contracts WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public Contract getById(int id) {
        String sql = "SELECT * FROM contracts WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Contract(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("tariff_id"),
                        rs.getDate("valid_until").toLocalDate(),
                        rs.getBoolean("is_active")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Contract> getAllContracts() {
        List<Contract> contracts = new ArrayList<>();
        String sql = "SELECT * FROM contracts";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                contracts.add(new Contract(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("tariff_id"),
                        rs.getDate("valid_until").toLocalDate(),
                        rs.getBoolean("is_active")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return contracts;
    }
}

