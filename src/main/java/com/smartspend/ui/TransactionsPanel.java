package com.smartspend.ui;

import com.smartspend.dao.TransactionDAO;
import com.smartspend.model.Transaction;
import com.smartspend.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

final class TransactionsPanel extends JPanel {
    private final User user;
    private final TransactionDAO dao = new TransactionDAO();
    private final JTextField search = new JTextField(22);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Date", "Type", "Category", "Description", "Amount"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    TransactionsPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(12, 12));
        setBackground(UiSupport.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JButton find = new JButton("Search");
        find.addActionListener(event -> refresh());
        search.addActionListener(event -> refresh());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search category, description, or date:"));
        searchPanel.add(search);
        searchPanel.add(find);
        add(searchPanel, BorderLayout.NORTH);

        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton add = new JButton("Add transaction");
        JButton edit = new JButton("Edit selected");
        JButton delete = new JButton("Delete selected");
        add.addActionListener(event -> editTransaction(null));
        edit.addActionListener(event -> {
            Transaction selected = selectedTransaction();
            if (selected != null) {
                editTransaction(selected);
            }
        });
        delete.addActionListener(event -> deleteSelected());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        add(actions, BorderLayout.SOUTH);
    }

    void refresh() {
        try {
            model.setRowCount(0);
            List<Transaction> records = dao.findAll(user.id(), search.getText());
            for (Transaction transaction : records) {
                model.addRow(new Object[]{
                        transaction.id(), transaction.date(), transaction.type(), transaction.category(),
                        transaction.description(), UiSupport.money(transaction.amount())
                });
            }
        } catch (SQLException exception) {
            showError(exception);
        }
    }

    private Transaction selectedTransaction() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction first.", "No selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int id = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        try {
            return dao.findAll(user.id(), "").stream().filter(item -> item.id() == id).findFirst().orElse(null);
        } catch (SQLException exception) {
            showError(exception);
            return null;
        }
    }

    private void editTransaction(Transaction existing) {
        JComboBox<String> type = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        JComboBox<String> category = new JComboBox<>();
        JTextField amount = new JTextField();
        JTextField description = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        Runnable updateCategories = () -> {
            String[] options = "INCOME".equals(type.getSelectedItem())
                    ? UiSupport.INCOME_CATEGORIES : UiSupport.EXPENSE_CATEGORIES;
            category.removeAllItems();
            for (String option : options) {
                category.addItem(option);
            }
        };
        type.addActionListener(event -> updateCategories.run());
        updateCategories.run();
        if (existing != null) {
            type.setSelectedItem(existing.type());
            category.setSelectedItem(existing.category());
            amount.setText(existing.amount().toPlainString());
            description.setText(existing.description());
            date.setText(existing.date().toString());
        }

        Object[] fields = {
                "Type", type,
                "Category", category,
                "Amount (positive)", amount,
                "Description", description,
                "Date (YYYY-MM-DD)", date
        };
        int choice = JOptionPane.showConfirmDialog(this, fields,
                existing == null ? "Add transaction" : "Edit transaction",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            BigDecimal value = new BigDecimal(amount.getText().trim());
            LocalDate transactionDate = LocalDate.parse(date.getText().trim());
            if (value.signum() <= 0 || value.scale() > 2 || value.precision() > 10) {
                throw new IllegalArgumentException("Enter a positive amount with up to 2 decimal places.");
            }
            dao.save(new Transaction(existing == null ? 0 : existing.id(), user.id(),
                    (String) type.getSelectedItem(), (String) category.getSelectedItem(), value,
                    description.getText().trim(), transactionDate));
            refresh();
        } catch (NumberFormatException | java.time.DateTimeException exception) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount and date in YYYY-MM-DD format.",
                    "Invalid transaction", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Invalid transaction",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException exception) {
            showError(exception);
        }
    }

    private void deleteSelected() {
        Transaction selected = selectedTransaction();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this transaction?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                dao.delete(selected.id(), user.id());
                refresh();
            } catch (SQLException exception) {
                showError(exception);
            }
        }
    }

    private void showError(SQLException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "Transaction operation failed", JOptionPane.ERROR_MESSAGE);
    }
}
