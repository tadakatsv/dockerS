package org.example.panel;

import org.example.model.Client;
import org.example.model.ConnectedArea;
import org.example.model.ConnectionRequest;
import org.example.model.Contract;
import org.example.DAO.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class ConnectionRequestPanel extends JPanel {
    private final ConnectionRequestDAO requestDAO = new ConnectionRequestDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ConnectedAreaDAO areaDAO = new ConnectedAreaDAO();
    private final ContractDAO contractDAO = new ContractDAO();

    private final JTable requestTable = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final JComboBox<ConnectedArea> areaCombo = new JComboBox<>();
    private final JComboBox<Contract> contractCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);
    private final JTextField statusField = new JTextField(10);

    private int selectedId = -1;

    public ConnectionRequestPanel() {
        setLayout(new BorderLayout());

        // Форма
        JPanel formPanel = new JPanel(new GridLayout(5, 2));
        formPanel.add(new JLabel("Клієнт:"));
        formPanel.add(clientCombo);
        formPanel.add(new JLabel("Зона:"));
        formPanel.add(areaCombo);
        formPanel.add(new JLabel("Контракт:"));
        formPanel.add(contractCombo);
        formPanel.add(new JLabel("Дата заявки (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Статус:"));
        formPanel.add(statusField);

        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");

        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        //  Таблиця
        tableModel.setColumnIdentifiers(new String[]{
                "ID", "Клієнт", "Зона", "Контракт", "Дата", "Статус"
        });
        requestTable.setModel(tableModel);
        add(new JScrollPane(requestTable), BorderLayout.CENTER);

        //  Видалення
        JButton deleteButton = new JButton("Видалити");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        //  Завантаження
        loadClients();
        loadAreas();
        loadContracts();
        loadRequests();

        // Дії кнопок
        addButton.addActionListener(e -> {
            Client client = (Client) clientCombo.getSelectedItem();
            ConnectedArea area = (ConnectedArea) areaCombo.getSelectedItem();
            Contract contract = (Contract) contractCombo.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText());
            String status = statusField.getText();

            requestDAO.addConnectionRequest(new ConnectionRequest(client.getId(), area.getId(), contract.getId(), date, status));
            clearForm();
            loadRequests();
        });

        updateButton.addActionListener(e -> {
            if (selectedId != -1) {
                Client client = (Client) clientCombo.getSelectedItem();
                ConnectedArea area = (ConnectedArea) areaCombo.getSelectedItem();
                Contract contract = (Contract) contractCombo.getSelectedItem();
                LocalDate date = LocalDate.parse(dateField.getText());
                String status = statusField.getText();

                requestDAO.updateConnectionRequest(new ConnectionRequest(selectedId, client.getId(), area.getId(), contract.getId(), date, status));
                clearForm();
                loadRequests();
                selectedId = -1;
            }
        });

        deleteButton.addActionListener(e -> {
            int row = requestTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) tableModel.getValueAt(row, 0);
                requestDAO.deleteConnectionRequest(id);
                clearForm();
                loadRequests();
            }
        });

        requestTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = requestTable.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    selectCombo(clientCombo, (String) tableModel.getValueAt(row, 1));
                    selectCombo(areaCombo, (String) tableModel.getValueAt(row, 2));
                    selectContract(contractCombo, (String) tableModel.getValueAt(row, 3));
                    dateField.setText((String) tableModel.getValueAt(row, 4));
                    statusField.setText((String) tableModel.getValueAt(row, 5));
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

    private void loadContracts() {
        contractCombo.removeAllItems();
        for (Contract c : contractDAO.getAllContracts()) contractCombo.addItem(c);
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        for (ConnectionRequest r : requestDAO.getAllConnectionRequests()) {
            Client client = clientDAO.getById(r.getClientId());
            ConnectedArea area = areaDAO.getById(r.getAreaId());
            Contract contract = contractDAO.getById(r.getContractId());

            tableModel.addRow(new Object[]{
                    r.getId(),
                    client.getName(),
                    area.getName(),
                    String.valueOf(contract.getId()),
                    r.getRequestDate().toString(),
                    r.getStatus()
            });
        }
    }

    private void selectCombo(JComboBox<?> combo, String name) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().equals(name)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectContract(JComboBox<Contract> combo, String idString) {
        int id = Integer.parseInt(idString);
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        clientCombo.setSelectedIndex(0);
        areaCombo.setSelectedIndex(0);
        contractCombo.setSelectedIndex(0);
        dateField.setText("");
        statusField.setText("");
    }
}
