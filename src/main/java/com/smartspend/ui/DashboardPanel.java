package com.smartspend.ui;

import com.smartspend.dao.TransactionDAO;
import com.smartspend.model.Transaction;
import com.smartspend.model.User;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class DashboardPanel extends JPanel {
    private final User user;
    private final TransactionDAO dao = new TransactionDAO();
    private final JLabel incomeValue = valueLabel();
    private final JLabel expenseValue = valueLabel();
    private final JLabel balanceValue = valueLabel();
    private final JLabel monthLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date", "Type", "Category", "Description", "Amount"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    DashboardPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(18, 18));
        setBackground(UiSupport.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("Your overview");
        title.setFont(UiSupport.font(24, true));
        title.setForeground(UiSupport.NAVY);
        monthLabel.setForeground(UiSupport.MUTED);
        titlePanel.add(title, BorderLayout.WEST);
        titlePanel.add(monthLabel, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.add(card("Income this month", incomeValue, UiSupport.GREEN));
        cards.add(card("Expenses this month", expenseValue, UiSupport.RED));
        cards.add(card("Net balance this month", balanceValue, UiSupport.BLUE));

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(titlePanel, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Recent activity"));
        add(scroll, BorderLayout.CENTER);
    }

    void refresh() {
        LocalDate today = LocalDate.now();
        LocalDate from = today.withDayOfMonth(1);
        LocalDate until = from.plusMonths(1);
        monthLabel.setText(today.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        try {
            BigDecimal income = dao.total(user.id(), "INCOME", from, until);
            BigDecimal expenses = dao.total(user.id(), "EXPENSE", from, until);
            incomeValue.setText(UiSupport.money(income));
            expenseValue.setText(UiSupport.money(expenses));
            balanceValue.setText(UiSupport.money(income.subtract(expenses)));
            tableModel.setRowCount(0);
            List<Transaction> recent = dao.findRecent(user.id(), 8);
            for (Transaction transaction : recent) {
                tableModel.addRow(new Object[]{
                        transaction.date(), transaction.type(), transaction.category(),
                        transaction.description(), UiSupport.money(transaction.amount())
                });
            }
        } catch (SQLException exception) {
            showError(exception);
        }
    }

    private JPanel card(String title, JLabel amount, Color color) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createEmptyBorder(16, 18, 16, 14)));
        JLabel heading = new JLabel(title);
        heading.setForeground(UiSupport.MUTED);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(amount, BorderLayout.CENTER);
        return panel;
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("$0.00");
        label.setFont(UiSupport.font(24, true));
        label.setForeground(UiSupport.NAVY);
        return label;
    }

    private void showError(SQLException exception) {
        javax.swing.JOptionPane.showMessageDialog(this, exception.getMessage(),
                "Could not load dashboard", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
