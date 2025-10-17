package org.example.DAO;

import org.example.DatabaseConnection;
import org.example.model.TariffPlan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TariffPlanDAO {

    public void addTariffPlan(TariffPlan plan) {
        String sql = "INSERT INTO tariff_plans (name, monthly_fee, speed, description) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, plan.getName());
            stmt.setDouble(2, plan.getMonthlyFee());
            stmt.setString(3, plan.getSpeed());
            stmt.setString(4, plan.getDescription());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTariffPlan(TariffPlan plan) {
        String sql = "UPDATE tariff_plans SET name = ?, monthly_fee = ?, speed = ?, description = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, plan.getName());
            stmt.setDouble(2, plan.getMonthlyFee());
            stmt.setString(3, plan.getSpeed());
            stmt.setString(4, plan.getDescription());
            stmt.setInt(5, plan.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteTariffPlan(int id) {
        String sql = "DELETE FROM tariff_plans WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<TariffPlan> getAllTariffPlans() {
        List<TariffPlan> plans = new ArrayList<>();
        String sql = "SELECT * FROM tariff_plans";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                TariffPlan plan = new TariffPlan(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("monthly_fee"),
                        rs.getString("speed"),
                        rs.getString("description")
                );
                plans.add(plan);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return plans;
    }
    public TariffPlan getById(int id) {
        String sql = "SELECT * FROM tariff_plans WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new TariffPlan(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("monthly_fee"),
                        rs.getString("speed"),
                        rs.getString("description")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

}
