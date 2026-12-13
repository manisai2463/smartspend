package com.smartspend.ui;

import com.smartspend.dao.BudgetDAO;
import com.smartspend.model.BudgetSummary;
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
import java.time.format.DateTimeFormatter;
import java.util.List;

final class BudgetsPanel extends JPanel {
    private final User user;
    private final BudgetDAO dao = new BudgetDAO();
    private final JLabel monthLabel = new JLabel();
    private final JComboBox<String> category = new JComboBox<>(UiSupport.EXPENSE_CATEGORIES);
    private final JTextField limit = new JTextField(12);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Category", "Monthly limit", "Spent", "Remaining", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    BudgetsPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(12, 14));
        setBackground(UiSupport.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Monthly budgets");
        title.setFont(UiSupport.font(24, true));
        title.setForeground(UiSupport.NAVY);
        monthLabel.setForeground(UiSupport.MUTED);
        top.add(title, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton save = new JButton("Save budget");
        save.addActionListener(event -> saveBudget());
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Set or update a category limit for this month"));
        form.add(new JLabel("Expense category"));
        form.add(category);
        form.add(new JLabel("Monthly limit"));
        form.add(limit);
        form.add(save);
        add(form, BorderLayout.SOUTH);
    }

    void refresh() {
        LocalDate now = LocalDate.now();
        monthLabel.setText(now.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        try {
            List<BudgetSummary> budgets = dao.findForMonth(user.id(), now.getMonthValue(), now.getYear());
            model.setRowCount(0);
            for (BudgetSummary budget : budgets) {
                BigDecimal ratio = budget.spent().divide(budget.limit(), 4, java.math.RoundingMode.HALF_UP);
                String status = ratio.compareTo(new BigDecimal("1")) >= 0
                        ? "Over budget"
                        : ratio.compareTo(new BigDecimal("0.8")) >= 0 ? "Near limit" : "On track";
                model.addRow(new Object[]{
                        budget.category(),
                        UiSupport.money(budget.limit()),
                        UiSupport.money(budget.spent()),
                        UiSupport.money(budget.remaining()),
                        status
                });
            }
        } catch (SQLException exception) {
            showError(exception);
        }
    }

    private void saveBudget() {
        try {
            BigDecimal amount = new BigDecimal(limit.getText().trim());
            if (amount.signum() <= 0 || amount.scale() > 2 || amount.precision() > 10) {
                throw new IllegalArgumentException("Enter a positive limit with up to 2 decimal places.");
            }
            LocalDate now = LocalDate.now();
            dao.save(user.id(), (String) category.getSelectedItem(), amount, now.getMonthValue(), now.getYear());
            limit.setText("");
            refresh();
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter a valid budget amount.",
                    "Invalid budget", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Invalid budget", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException exception) {
            showError(exception);
        }
    }

    private void showError(SQLException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "Budget operation failed", JOptionPane.ERROR_MESSAGE);
    }
}
