package org.example.panel;

import org.example.model.Client;
import org.example.DAO.ClientDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;


public class ClientPanel extends JPanel {
    private final ClientDAO clientDAO = new ClientDAO();
    private final JTable clientTable = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JTextField nameField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);
    private final JTextField contactField = new JTextField(20);

    private int selectedClientId = -1;

    public ClientPanel() {
        setLayout(new BorderLayout());

        // Форма
        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        formPanel.add(new JLabel("ПІБ:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Адреса:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Контакти:"));
        formPanel.add(contactField);

        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");
        JButton deleteButton = new JButton("Видалити");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);
        formPanel.add(addButton);
        formPanel.add(updateButton);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        bottomPanel.add(deleteButton);

        add(formPanel, BorderLayout.NORTH);

        // Таблиця
        tableModel.setColumnIdentifiers(new String[]{"ID", "ПІБ", "Адреса", "Контакт"});
        clientTable.setModel(tableModel);
        JScrollPane scrollPane = new JScrollPane(clientTable);
        add(scrollPane, BorderLayout.CENTER);

        loadClients();

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String address = addressField.getText();
            String contact = contactField.getText();
            clientDAO.addClient(new Client(name, address, contact));
            clearForm();
            loadClients();
        });
        deleteButton.addActionListener(e -> {
            int selectedRow = clientTable.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                clientDAO.deleteClient(id);
                clearForm();
                loadClients();
                selectedClientId = -1;
            }
        });

        updateButton.addActionListener(e -> {
            if (selectedClientId != -1) {
                String name = nameField.getText();
                String address = addressField.getText();
                String contact = contactField.getText();
                clientDAO.updateClient(new Client(selectedClientId, name, address, contact));
                clearForm();
                loadClients();
                selectedClientId = -1;
            }
        });

        clientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = clientTable.getSelectedRow();
                if (selectedRow >= 0) {
                    selectedClientId = (int) tableModel.getValueAt(selectedRow, 0);
                    nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
                    addressField.setText((String) tableModel.getValueAt(selectedRow, 2));
                    contactField.setText((String) tableModel.getValueAt(selectedRow, 3));
                }
            }
        });
    }

    private void clearForm() {
        nameField.setText("");
        addressField.setText("");
        contactField.setText("");
    }

    private void loadClients() {
        tableModel.setRowCount(0);
        for (Client c : clientDAO.getAllClients()) {
            tableModel.addRow(new Object[]{c.getId(), c.getName(), c.getAddress(), c.getContactInfo()});
        }
    }
}
