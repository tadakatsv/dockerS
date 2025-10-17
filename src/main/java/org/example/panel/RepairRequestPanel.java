package org.example.panel;

import org.example.model.Client;
import org.example.model.ConnectedArea;
import org.example.model.Contract;
import org.example.DAO.*;
import org.example.model.RepairRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class RepairRequestPanel extends JPanel {
    private final RepairRequestDAO repairDAO = new RepairRequestDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ConnectedAreaDAO areaDAO = new ConnectedAreaDAO();
    private final ContractDAO contractDAO = new ContractDAO();

    private final JTable repairTable = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final JComboBox<ConnectedArea> areaCombo = new JComboBox<>();
    private final JComboBox<Contract> contractCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);
    private final JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"Високий", "Середній", "Низький"});
    private final JTextField statusField = new JTextField(10);

    private int selectedId = -1;

    public RepairRequestPanel() {
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(6, 2));
        formPanel.add(new JLabel("Клієнт:"));
        formPanel.add(clientCombo);
        formPanel.add(new JLabel("Зона:"));
        formPanel.add(areaCombo);
        formPanel.add(new JLabel("Контракт:"));
        formPanel.add(contractCombo);
        formPanel.add(new JLabel("Дата (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Пріоритет:"));
        formPanel.add(priorityCombo);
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

        // JTable
        tableModel.setColumnIdentifiers(new String[]{
                "ID", "Клієнт", "Зона", "Контракт", "Дата", "Пріоритет", "Статус"
        });
        repairTable.setModel(tableModel);
        add(new JScrollPane(repairTable), BorderLayout.CENTER);

        // BottomPanel для видалення
        JButton deleteButton = new JButton("Видалити");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadClients();
        loadAreas();
        loadContracts();
        loadRequests();

        addButton.addActionListener(e -> {
            Client client = (Client) clientCombo.getSelectedItem();
            ConnectedArea area = (ConnectedArea) areaCombo.getSelectedItem();
            Contract contract = (Contract) contractCombo.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText());
            String priority = (String) priorityCombo.getSelectedItem();
            String status = statusField.getText();

            repairDAO.addRepairRequest(new RepairRequest(
                    client.getId(), area.getId(), contract.getId(), date, priority, status
            ));
            clearForm();
            loadRequests();
        });

        updateButton.addActionListener(e -> {
            if (selectedId != -1) {
                Client client = (Client) clientCombo.getSelectedItem();
                ConnectedArea area = (ConnectedArea) areaCombo.getSelectedItem();
                Contract contract = (Contract) contractCombo.getSelectedItem();
                LocalDate date = LocalDate.parse(dateField.getText());
                String priority = (String) priorityCombo.getSelectedItem();
                String status = statusField.getText();

                repairDAO.updateRepairRequest(new RepairRequest(
                        selectedId, client.getId(), area.getId(), contract.getId(), date, priority, status
                ));
                clearForm();
                loadRequests();
                selectedId = -1;
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = repairTable.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                repairDAO.deleteRepairRequest(id);
                clearForm();
                loadRequests();
            }
        });

        repairTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = repairTable.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    selectInCombo(clientCombo, (String) tableModel.getValueAt(row, 1));
                    selectInCombo(areaCombo, (String) tableModel.getValueAt(row, 2));
                    selectInContractCombo(contractCombo, (String) tableModel.getValueAt(row, 3));
                    dateField.setText((String) tableModel.getValueAt(row, 4));
                    priorityCombo.setSelectedItem(tableModel.getValueAt(row, 5));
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

    private void loadContracts() {
        contractCombo.removeAllItems();
        for (Contract c : contractDAO.getAllContracts()) contractCombo.addItem(c);
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        for (RepairRequest r : repairDAO.getAllRepairRequests()) {
            Client client = clientDAO.getById(r.getClientId());
            ConnectedArea area = areaDAO.getById(r.getAreaId());
            Contract contract = contractDAO.getById(r.getContractId());

            tableModel.addRow(new Object[]{
                    r.getId(),
                    client.getName(),
                    area.getName(),
                    contract.getId(),
                    r.getSubmittedDate().toString(),
                    r.getPriority(),
                    r.getStatus()
            });
        }
    }

    private void selectInCombo(JComboBox<?> combo, String name) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().equals(name)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectInContractCombo(JComboBox<Contract> combo, String idString) {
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
        priorityCombo.setSelectedIndex(0);
        statusField.setText("");
    }
}
