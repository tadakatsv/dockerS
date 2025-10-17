package org.example.panel;

import org.example.model.Client;
import org.example.model.Contract;
import org.example.DAO.ClientDAO;
import org.example.DAO.ContractDAO;
import org.example.model.TariffPlan;
import org.example.DAO.TariffPlanDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class ContractPanel extends JPanel {
    private final ContractDAO contractDAO = new ContractDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final TariffPlanDAO tariffDAO = new TariffPlanDAO();

    private final JTable contractTable = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final JComboBox<TariffPlan> tariffCombo = new JComboBox<>();
    private final JTextField validUntilField = new JTextField(10);
    private final JCheckBox activeCheck = new JCheckBox("Активний");

    private int selectedContractId = -1;

    public ContractPanel() {
        setLayout(new BorderLayout());

        //  Верхня форма
        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        formPanel.add(new JLabel("Клієнт:"));
        formPanel.add(clientCombo);
        formPanel.add(new JLabel("Тарифний план:"));
        formPanel.add(tariffCombo);
        formPanel.add(new JLabel("Дійсний до (YYYY-MM-DD):"));
        formPanel.add(validUntilField);
        formPanel.add(new JLabel("Статус:"));
        formPanel.add(activeCheck);

        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        //  Таблиця
        tableModel.setColumnIdentifiers(new String[]{
                "ID", "Клієнт", "Тариф", "Дійсний до", "Активний"
        });
        contractTable.setModel(tableModel);
        JScrollPane scrollPane = new JScrollPane(contractTable);
        add(scrollPane, BorderLayout.CENTER);

        //  Нижня кнопка "Видалити"
        JButton deleteButton = new JButton("Видалити");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        //  Завантаження даних
        loadClients();
        loadTariffs();
        loadContracts();

        //  Дії
        addButton.addActionListener(e -> {
            Client client = (Client) clientCombo.getSelectedItem();
            TariffPlan tariff = (TariffPlan) tariffCombo.getSelectedItem();
            LocalDate validUntil = LocalDate.parse(validUntilField.getText());
            boolean isActive = activeCheck.isSelected();

            contractDAO.addContract(new Contract(client.getId(), tariff.getId(), validUntil, isActive));
            clearForm();
            loadContracts();
        });

        updateButton.addActionListener(e -> {
            if (selectedContractId != -1) {
                Client client = (Client) clientCombo.getSelectedItem();
                TariffPlan tariff = (TariffPlan) tariffCombo.getSelectedItem();
                LocalDate validUntil = LocalDate.parse(validUntilField.getText());
                boolean isActive = activeCheck.isSelected();

                contractDAO.updateContract(new Contract(selectedContractId, client.getId(), tariff.getId(), validUntil, isActive));
                clearForm();
                loadContracts();
                selectedContractId = -1;
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = contractTable.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                contractDAO.deleteContract(id);
                clearForm();
                loadContracts();
                selectedContractId = -1;
            }
        });

        contractTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = contractTable.getSelectedRow();
                if (selectedRow >= 0) {
                    selectedContractId = (int) tableModel.getValueAt(selectedRow, 0);
                    selectClientByName((String) tableModel.getValueAt(selectedRow, 1));
                    selectTariffByName((String) tableModel.getValueAt(selectedRow, 2));
                    validUntilField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    activeCheck.setSelected((boolean) tableModel.getValueAt(selectedRow, 4));
                }
            }
        });
    }

    private void loadClients() {
        clientCombo.removeAllItems();
        for (Client c : clientDAO.getAllClients()) {
            clientCombo.addItem(c);
        }
    }

    private void loadTariffs() {
        tariffCombo.removeAllItems();
        for (TariffPlan t : tariffDAO.getAllTariffPlans()) {
            tariffCombo.addItem(t);
        }
    }

    private void loadContracts() {
        tableModel.setRowCount(0);
        for (Contract c : contractDAO.getAllContracts()) {
            Client client = clientDAO.getById(c.getClientId());
            TariffPlan tariff = tariffDAO.getById(c.getTariffId());
            tableModel.addRow(new Object[]{
                    c.getId(),
                    client.getName(),
                    tariff.getName(),
                    c.getValidUntil().toString(),
                    c.isActive()
            });
        }
    }

    private void selectClientByName(String name) {
        for (int i = 0; i < clientCombo.getItemCount(); i++) {
            if (clientCombo.getItemAt(i).getName().equals(name)) {
                clientCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectTariffByName(String name) {
        for (int i = 0; i < tariffCombo.getItemCount(); i++) {
            if (tariffCombo.getItemAt(i).getName().equals(name)) {
                tariffCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        clientCombo.setSelectedIndex(0);
        tariffCombo.setSelectedIndex(0);
        validUntilField.setText("");
        activeCheck.setSelected(false);
    }
}

