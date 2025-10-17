package org.example.panel;

import org.example.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class AnalyticsPanel extends JPanel {

    private final JTextArea output = new JTextArea();

    public AnalyticsPanel() {
        setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 5, 5));

        JButton activeAreasBtn = new JButton(" Активні зони");
        JButton groupedConnectionsBtn = new JButton(" Підключення по зонах");
        JButton topClientBtn = new JButton(" ТОП клієнт");
        JButton periodRequestsBtn = new JButton(" Заявки за період");
        JButton unpaidBtn = new JButton(" Неоплачені рахунки");

        buttonPanel.add(activeAreasBtn);
        buttonPanel.add(groupedConnectionsBtn);
        buttonPanel.add(topClientBtn);
        buttonPanel.add(periodRequestsBtn);
        buttonPanel.add(unpaidBtn);

        output.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(output);

        add(buttonPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);

        // Події на кнопки
        activeAreasBtn.addActionListener(this::showActiveAreas);
        groupedConnectionsBtn.addActionListener(this::showGroupedConnections);
        topClientBtn.addActionListener(this::showTopClient);
        periodRequestsBtn.addActionListener(this::showRequestsByPeriod);
        unpaidBtn.addActionListener(this::showUnpaidInvoices);
    }

    private void showActiveAreas(ActionEvent e) {
        String sql = """
            SELECT DISTINCT a.name
            FROM connected_areas a
            JOIN connection_requests r ON a.id = r.area_id
            """;
        runQuery(sql);
    }

    private void showGroupedConnections(ActionEvent e) {
        String sql = """
            SELECT a.name, COUNT(*) AS total_requests
            FROM connection_requests r
            JOIN connected_areas a ON r.area_id = a.id
            GROUP BY a.name
            ORDER BY total_requests DESC
            """;
        runQuery(sql);
    }

    private void showTopClient(ActionEvent e) {
        String sql = """
            SELECT c.name, COUNT(*) AS total
            FROM connection_requests r
            JOIN clients c ON r.client_id = c.id
            GROUP BY c.name
            HAVING COUNT(*) >= ALL (
                SELECT COUNT(*) FROM connection_requests GROUP BY client_id
            )
            """;
        runQuery(sql);
    }

    private void showRequestsByPeriod(ActionEvent e) {
        String start = JOptionPane.showInputDialog("Дата з (YYYY-MM-DD):");
        String end = JOptionPane.showInputDialog("Дата по (YYYY-MM-DD):");
        if (start == null || end == null) return;

        String sql = """
            SELECT * FROM connection_requests
            WHERE request_date BETWEEN ? AND ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(start));
            stmt.setDate(2, Date.valueOf(end));
            ResultSet rs = stmt.executeQuery();

            output.setText(resultSetToString(rs));

        } catch (Exception ex) {
            output.setText("❌ Помилка: " + ex.getMessage());
        }
    }

    private void showUnpaidInvoices(ActionEvent e) {
        String sql = """
            SELECT i.id, c.name AS client, i.amount_due, i.issued_date
            FROM invoices i
            JOIN contracts ct ON i.contract_id = ct.id
            JOIN clients c ON ct.client_id = c.id
            WHERE i.is_paid = false
            """;
        runQuery(sql);
    }

    private void runQuery(String sql) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            output.setText(resultSetToString(rs));

        } catch (Exception ex) {
            output.setText("❌ Помилка: " + ex.getMessage());
        }
    }

    private String resultSetToString(ResultSet rs) throws SQLException {
        StringBuilder sb = new StringBuilder();
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();

        while (rs.next()) {
            for (int i = 1; i <= cols; i++) {
                sb.append(meta.getColumnLabel(i)).append(": ").append(rs.getString(i)).append("  ");
            }
            sb.append("\n");
        }

        return sb.length() == 0 ? "Нічого не знайдено." : sb.toString();
    }
}
