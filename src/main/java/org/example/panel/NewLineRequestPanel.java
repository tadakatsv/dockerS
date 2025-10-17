package org.example.panel;// NewLineRequestPanel.java
import org.example.model.Client;
import org.example.model.ConnectedArea;
import org.example.DAO.ClientDAO;
import org.example.DAO.ConnectedAreaDAO;
import org.example.DAO.NewLineRequestDAO;
import org.example.model.NewLineRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class NewLineRequestPanel extends JPanel {
    private final NewLineRequestDAO requestDAO = new NewLineRequestDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ConnectedAreaDAO areaDAO = new ConnectedAreaDAO();

    private final JTable table = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final JComboBox<ConnectedArea> areaCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);
    private final JTextField materialsField = new JTextField(10);
    private final JTextField commentField = new JTextField(10);
    private final JTextField statusField = new JTextField(10);

    private int selectedId = -1;

    public NewLineRequestPanel() {
        setLayout(new BorderLayout());

        //  Форма
        JPanel formPanel = new JPanel(new GridLayout(6, 2));
        formPanel.add(new JLabel("Клієнт:"));
        formPanel.add(clientCombo);
        formPanel.add(new JLabel("Зона:"));
        formPanel.add(areaCombo);
        formPanel.add(new JLabel("Дата (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Матеріали:"));
        formPanel.add(materialsField);
        formPanel.add(new JLabel("Коментар:"));
        formPanel.add(commentField);
        formPanel.add(new JLabel("Статус:"));
        formPanel.add(statusField);

        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");

        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(updateButton);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // 📋 Таблиця
        tableModel.setColumnIdentifiers(new String[]{"ID", "Клієнт", "Зона", "Дата", "Матеріали", "Коментар", "Статус"});
        table.setModel(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ❌ Видалення
        JButton deleteButton = new JButton("Видалити");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // 📦 Завантаження
        loadClients();
        loadAreas();
        loadRequests();

        // 🔘 Дії
        addButton.addActionListener(e -> {
            Client client = (Client) clientCombo.getSelectedItem();
            ConnectedArea area = (ConnectedArea) areaCombo.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText());
            String materials = materialsField.getText();
            String comment = commentField.getText();
            String status = statusField.getText();

            requestDAO.addRequest(new NewLineRequest(client.getId(), area.getId(), date, materials, comment, status));
            clearForm();
            loadRequests();
        });

        updateButton.addActionListener(e -> {
            if (selectedId != -1) {
                Client client = (Client) clientCombo.getSelectedItem();
                ConnectedArea area = (ConnectedArea) areaCombo.getSelectedItem();
                LocalDate date = LocalDate.parse(dateField.getText());
                String materials = materialsField.getText();
                String comment = commentField.getText();
                String status = statusField.getText();

                requestDAO.updateRequest(new NewLineRequest(selectedId, client.getId(), area.getId(), date, materials, comment, status));
                clearForm();
                loadRequests();
                selectedId = -1;
            }
        });

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) tableModel.getValueAt(row, 0);
                requestDAO.deleteRequest(id);
                clearForm();
                loadRequests();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    selectCombo(clientCombo, (String) tableModel.getValueAt(row, 1));
                    selectCombo(areaCombo, (String) tableModel.getValueAt(row, 2));
                    dateField.setText((String) tableModel.getValueAt(row, 3));
                    materialsField.setText((String) tableModel.getValueAt(row, 4));
                    commentField.setText((String) tableModel.getValueAt(row, 5));
                    statusField.setText((String) tableModel.getValueAt(row, 6));
                }
            }
        });
    }

    private void loadClients() {
        clientCombo.removeAllItems();
        for (Client c : clientDAO.getAllClients()) clientCombo.addItem(c);
    }

    private void loadAreas() {
        areaCombo.removeAllItems();
        for (ConnectedArea a : areaDAO.getAllAreas()) areaCombo.addItem(a);
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        for (NewLineRequest r : requestDAO.getAllRequests()) {
            Client client = clientDAO.getById(r.getClientId());
            ConnectedArea area = areaDAO.getById(r.getAreaId());

            tableModel.addRow(new Object[]{
                    r.getId(),
                    client.getName(),
                    area.getName(),
                    r.getSubmittedDate().toString(),
                    r.getMaterialsNeeded(),
                    r.getComment(),
                    r.getStatus()
            });
        }
    }

    private void selectCombo(JComboBox<?> combo, String value) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().equals(value)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        clientCombo.setSelectedIndex(0);
        areaCombo.setSelectedIndex(0);
        dateField.setText("");
        materialsField.setText("");
        commentField.setText("");
        statusField.setText("");
    }
}

