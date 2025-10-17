package org.example.panel;

import org.example.DAO.TariffPlanDAO;
import org.example.model.TariffPlan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TariffPlanPanel extends JPanel {
    private final TariffPlanDAO tariffDAO = new TariffPlanDAO();
    private final JTable tariffTable = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JTextField nameField = new JTextField(20);
    private final JTextField feeField = new JTextField(10);
    private final JTextField speedField = new JTextField(10);
    private final JTextField descriptionField = new JTextField(20);

    private int selectedTariffId = -1;

    public TariffPlanPanel() {
        setLayout(new BorderLayout());

        // Верхня панель форми
        JPanel formPanel = new JPanel(new GridLayout(5, 2));
        formPanel.add(new JLabel("Назва тарифу:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Щомісячна плата:"));
        formPanel.add(feeField);
        formPanel.add(new JLabel("Швидкість:"));
        formPanel.add(speedField);
        formPanel.add(new JLabel("Опис:"));
        formPanel.add(descriptionField);

        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");
        JButton deleteButton = new JButton("Видалити");

        formPanel.add(addButton);
        formPanel.add(updateButton);

        add(formPanel, BorderLayout.NORTH);

        // Таблиця
        tableModel.setColumnIdentifiers(new String[]{"ID", "Назва", "Ціна", "Швидкість", "Опис"});
        tariffTable.setModel(tableModel);
        JScrollPane scrollPane = new JScrollPane(tariffTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadTariffs();

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            double fee = Double.parseDouble(feeField.getText());
            String speed = speedField.getText();
            String description = descriptionField.getText();

            tariffDAO.addTariffPlan(new TariffPlan(name, fee, speed, description));
            clearForm();
            loadTariffs();
        });

        updateButton.addActionListener(e -> {
            if (selectedTariffId != -1) {
                String name = nameField.getText();
                double fee = Double.parseDouble(feeField.getText());
                String speed = speedField.getText();
                String description = descriptionField.getText();

                tariffDAO.updateTariffPlan(new TariffPlan(selectedTariffId, name, fee, speed, description));
                clearForm();
                loadTariffs();
                selectedTariffId = -1;
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = tariffTable.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                tariffDAO.deleteTariffPlan(id);
                clearForm();
                loadTariffs();
            }
        });

        tariffTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tariffTable.getSelectedRow();
                if (selectedRow >= 0) {
                    selectedTariffId = (int) tableModel.getValueAt(selectedRow, 0);
                    nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
                    feeField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
                    speedField.setText((String) tableModel.getValueAt(selectedRow, 3));
                    descriptionField.setText((String) tableModel.getValueAt(selectedRow, 4));
                }
            }
        });
    }

    private void clearForm() {
        nameField.setText("");
        feeField.setText("");
        speedField.setText("");
        descriptionField.setText("");
    }

    private void loadTariffs() {
        tableModel.setRowCount(0);
        for (TariffPlan t : tariffDAO.getAllTariffPlans()) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getName(),
                    t.getMonthlyFee(),
                    t.getSpeed(),
                    t.getDescription()
            });
        }
    }
}
