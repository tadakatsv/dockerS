package org.example.DAO;

import org.example.DatabaseConnection;
import org.example.model.Invoice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public void addInvoice(Invoice i) {
        String sql = "INSERT INTO invoices (contract_id, amount_due, issued_date, is_paid) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, i.getContractId());
            stmt.setDouble(2, i.getAmountDue());
            stmt.setDate(3, Date.valueOf(i.getIssuedDate()));
            stmt.setBoolean(4, i.isPaid());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public Invoice getById(int id) {
        String sql = "SELECT * FROM invoices WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Invoice(
                            rs.getInt("id"),
                            rs.getInt("contract_id"),
                            rs.getDouble("amount_due"),
                            rs.getDate("issued_date").toLocalDate(),
                            rs.getBoolean("is_paid")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void updateInvoice(Invoice i) {
        String sql = "UPDATE invoices SET contract_id = ?, amount_due = ?, issued_date = ?, is_paid = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, i.getContractId());
            stmt.setDouble(2, i.getAmountDue());
            stmt.setDate(3, Date.valueOf(i.getIssuedDate()));
            stmt.setBoolean(4, i.isPaid());
            stmt.setInt(5, i.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteInvoice(int id) {
        String sql = "DELETE FROM invoices WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT * FROM invoices";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Invoice(
                        rs.getInt("id"),
                        rs.getInt("contract_id"),
                        rs.getDouble("amount_due"),
                        rs.getDate("issued_date").toLocalDate(),
                        rs.getBoolean("is_paid")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}

