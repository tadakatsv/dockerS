package org.example.panel;

import org.example.DAO.MaterialDAO;
import org.example.model.Material;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MaterialPanel extends JPanel {
    private final MaterialDAO dao = new MaterialDAO();
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel();

    private final JTextField nameField = new JTextField(10);
    private final JTextField quantityField = new JTextField(5);

    private int selectedId = -1;

    public MaterialPanel() {
        setLayout(new BorderLayout());

        //  Форма
        JPanel form = new JPanel(new GridLayout(2, 2));
        form.add(new JLabel("Назва:"));
        nameField.setEditable(true);
        form.add(nameField);
        form.add(new JLabel("Кількість:"));
        form.add(quantityField);

        JButton addBtn = new JButton("Додати");
        JButton updateBtn = new JButton("Змінити кількість");

        JPanel top = new JPanel(new BorderLayout());
        JPanel btns = new JPanel();
        btns.add(addBtn);
        btns.add(updateBtn);
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        //  Таблиця
        model.setColumnIdentifiers(new String[]{"ID", "Назва", "Кількість"});
        table.setModel(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ❌ Видалення
        JButton deleteBtn = new JButton("Видалити");
        JPanel bottom = new JPanel();
        bottom.add(deleteBtn);
        add(bottom, BorderLayout.SOUTH);

        loadData();

        //  Додати новий матеріал (назва + кількість)
        addBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Назва нового матеріалу:");
            if (name != null && !name.trim().isEmpty()) {
                try {
                    int qty = Integer.parseInt(quantityField.getText());
                    dao.addMaterial(new Material(name.trim(), qty));
                    clear();
                    loadData();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Кількість має бути числом.");
                }
            }
        });

        //  Оновити тільки кількість
        updateBtn.addActionListener(e -> {
            if (selectedId != -1) {
                try {
                    int qty = Integer.parseInt(quantityField.getText());
                    dao.updateQuantity(selectedId, qty);
                    clear();
                    loadData();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Кількість має бути числом.");
                }
            }
        });

        //  Видалити
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                dao.deleteMaterial(id);
                clear();
                loadData();
            }
        });

        // ️ Обрати для редагування
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) model.getValueAt(row, 0);
                    nameField.setText((String) model.getValueAt(row, 1));
                    quantityField.setText(model.getValueAt(row, 2).toString());
                }
            }
        });
    }

    private void loadData() {
        model.setRowCount(0);
        for (Material m : dao.getAllMaterials()) {
            model.addRow(new Object[]{m.getId(), m.getName(), m.getQuantity()});
        }
    }

    private void clear() {
        nameField.setText("");
        quantityField.setText("");
        table.clearSelection();
        selectedId = -1;
    }
}

