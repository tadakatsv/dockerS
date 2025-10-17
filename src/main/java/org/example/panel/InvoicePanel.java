package org.example.panel;

import org.example.model.Contract;
import org.example.DAO.ContractDAO;
import org.example.DAO.InvoiceDAO;
import org.example.model.Invoice;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class InvoicePanel extends JPanel {
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final ContractDAO contractDAO = new ContractDAO();

    private final JTable invoiceTable = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel();

    private final JComboBox<Contract> contractCombo = new JComboBox<>();
    private final JTextField amountField = new JTextField(10);
    private final JTextField dateField = new JTextField(10);
    private final JCheckBox paidCheck = new JCheckBox("Оплачено");

    private int selectedId = -1;

    public InvoicePanel() {
        setLayout(new BorderLayout());

        //  Форма
        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        formPanel.add(new JLabel("Контракт:"));
        formPanel.add(contractCombo);
        formPanel.add(new JLabel("Сума до сплати:"));
        formPanel.add(amountField);
        formPanel.add(new JLabel("Дата (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Оплата:"));
        formPanel.add(paidCheck);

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
        tableModel.setColumnIdentifiers(new String[]{"ID", "Контракт", "Сума", "Дата", "Оплачено"});
        invoiceTable.setModel(tableModel);
        add(new JScrollPane(invoiceTable), BorderLayout.CENTER);

        //  Видалення
        JButton deleteButton = new JButton("Видалити");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        //  Завантаження
        loadContracts();
        loadInvoices();

        //  Події
        addButton.addActionListener(e -> {
            Contract contract = (Contract) contractCombo.getSelectedItem();
            double amount = Double.parseDouble(amountField.getText());
            LocalDate date = LocalDate.parse(dateField.getText());
            boolean paid = paidCheck.isSelected();

            invoiceDAO.addInvoice(new Invoice(contract.getId(), amount, date, paid));
            clearForm();
            loadInvoices();
        });

        updateButton.addActionListener(e -> {
            if (selectedId != -1) {
                Contract contract = (Contract) contractCombo.getSelectedItem();
                double amount = Double.parseDouble(amountField.getText());
                LocalDate date = LocalDate.parse(dateField.getText());
                boolean paid = paidCheck.isSelected();

                invoiceDAO.updateInvoice(new Invoice(selectedId, contract.getId(), amount, date, paid));
                clearForm();
                loadInvoices();
                selectedId = -1;
            }
        });

        deleteButton.addActionListener(e -> {
            int row = invoiceTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) tableModel.getValueAt(row, 0);
                invoiceDAO.deleteInvoice(id);
                clearForm();
                loadInvoices();
            }
        });

        invoiceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = invoiceTable.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    selectContractById((String) tableModel.getValueAt(row, 1));
                    amountField.setText(tableModel.getValueAt(row, 2).toString());
                    dateField.setText(tableModel.getValueAt(row, 3).toString());
                    paidCheck.setSelected((boolean) tableModel.getValueAt(row, 4));
                }
            }
        });
    }

    private void loadContracts() {
        contractCombo.removeAllItems();
        for (Contract c : contractDAO.getAllContracts()) {
            contractCombo.addItem(c);
        }
    }

    private void loadInvoices() {
        tableModel.setRowCount(0);
        for (Invoice i : invoiceDAO.getAllInvoices()) {
            tableModel.addRow(new Object[]{
                    i.getId(),
                    String.valueOf(i.getContractId()),
                    i.getAmountDue(),
                    i.getIssuedDate().toString(),
                    i.isPaid()
            });
        }
    }

    private void selectContractById(String idStr) {
        int id = Integer.parseInt(idStr);
        for (int i = 0; i < contractCombo.getItemCount(); i++) {
            if (contractCombo.getItemAt(i).getId() == id) {
                contractCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        contractCombo.setSelectedIndex(0);
        amountField.setText("");
        dateField.setText("");
        paidCheck.setSelected(false);
    }
}
