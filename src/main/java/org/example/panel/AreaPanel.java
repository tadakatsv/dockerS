package org.example.panel;

import org.example.model.ConnectedArea;
import org.example.DAO.ConnectedAreaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AreaPanel extends JPanel {
    private final ConnectedAreaDAO dao = new ConnectedAreaDAO();
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel();

    private final JTextField nameField = new JTextField(10);
    private final JCheckBox connectedCheck = new JCheckBox("Підключено");

    private int selectedId = -1;

    public AreaPanel() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(2, 2));
        form.add(new JLabel("Назва зони:"));
        form.add(nameField);
        form.add(new JLabel(""));
        form.add(connectedCheck);

        JButton addBtn = new JButton("Додати");
        JButton updateBtn = new JButton("Оновити");

        JPanel top = new JPanel(new BorderLayout());
        JPanel btns = new JPanel();
        btns.add(addBtn);
        btns.add(updateBtn);
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model.setColumnIdentifiers(new String[]{"ID", "Назва", "Підключено"});
        table.setModel(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton deleteBtn = new JButton("Видалити");
        JPanel bottom = new JPanel();
        bottom.add(deleteBtn);
        add(bottom, BorderLayout.SOUTH);

        loadData();

        addBtn.addActionListener(e -> {
            dao.addArea(new ConnectedArea(nameField.getText(), connectedCheck.isSelected()));
            clear();
            loadData();
        });

        updateBtn.addActionListener(e -> {
            if (selectedId != -1) {
                dao.updateArea(new ConnectedArea(selectedId, nameField.getText(), connectedCheck.isSelected()));
                clear();
                loadData();
                selectedId = -1;
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                dao.deleteArea((int) model.getValueAt(row, 0));
                clear();
                loadData();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    selectedId = (int) model.getValueAt(r, 0);
                    nameField.setText((String) model.getValueAt(r, 1));
                    connectedCheck.setSelected((boolean) model.getValueAt(r, 2));
                }
            }
        });
    }

    private void loadData() {
        model.setRowCount(0);
        for (ConnectedArea a : dao.getAllAreas()) {
            model.addRow(new Object[]{a.getId(), a.getName(), a.isConnected()});
        }
    }

    private void clear() {
        nameField.setText("");
        connectedCheck.setSelected(false);
        table.clearSelection();
    }
}
