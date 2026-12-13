package com.smartspend.ui;

import com.smartspend.dao.TransactionDAO;
import com.smartspend.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class ReportsPanel extends JPanel {
    private final User user;
    private final TransactionDAO dao = new TransactionDAO();
    private final JTextField month = new JTextField(LocalDate.now().toString().substring(0, 7), 8);
    private final JLabel income = metricLabel();
    private final JLabel expenses = metricLabel();
    private final JLabel balance = metricLabel();
    private final JLabel highest = new JLabel("Highest spending category: —");
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Category", "Expenses"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final CategoryChart chart = new CategoryChart();

    ReportsPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(12, 14));
        setBackground(UiSupport.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JButton show = new JButton("View report");
        show.addActionListener(event -> refresh());
        month.addActionListener(event -> refresh());
        JPanel picker = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        picker.setOpaque(false);
        picker.add(new JLabel("Month (YYYY-MM)"));
        picker.add(month);
        picker.add(show);
        JLabel title = new JLabel("Reports & analytics");
        title.setFont(UiSupport.font(24, true));
        title.setForeground(UiSupport.NAVY);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(picker, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new java.awt.GridLayout(1, 3, 12, 0));
        metrics.setOpaque(false);
        metrics.add(metric("Monthly income", income, UiSupport.GREEN));
        metrics.add(metric("Monthly expenses", expenses, UiSupport.RED));
        metrics.add(metric("Net balance", balance, UiSupport.BLUE));
        JPanel summary = new JPanel(new BorderLayout(0, 12));
        summary.setOpaque(false);
        summary.add(metrics, BorderLayout.NORTH);
        highest.setForeground(UiSupport.NAVY);
        highest.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        summary.add(highest, BorderLayout.SOUTH);
        add(summary, BorderLayout.CENTER);

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Expense by category"));
        chart.setBorder(BorderFactory.createTitledBorder("Category comparison"));
        JPanel detail = new JPanel(new java.awt.GridLayout(1, 2, 14, 0));
        detail.setOpaque(false);
        detail.add(tableScroll);
        detail.add(chart);
        add(detail, BorderLayout.SOUTH);
    }

    void refresh() {
        try {
            LocalDate from = LocalDate.parse(month.getText().trim() + "-01");
            LocalDate until = from.plusMonths(1);
            BigDecimal incomeTotal = dao.total(user.id(), "INCOME", from, until);
            BigDecimal expenseTotal = dao.total(user.id(), "EXPENSE", from, until);
            income.setText(UiSupport.money(incomeTotal));
            expenses.setText(UiSupport.money(expenseTotal));
            balance.setText(UiSupport.money(incomeTotal.subtract(expenseTotal)));

            List<TransactionDAO.CategoryTotal> totals = dao.expenseTotalsByCategory(user.id(), from, until);
            model.setRowCount(0);
            List<ChartEntry> chartEntries = new ArrayList<>();
            for (TransactionDAO.CategoryTotal total : totals) {
                model.addRow(new Object[]{total.category(), UiSupport.money(total.amount())});
                chartEntries.add(new ChartEntry(total.category(), total.amount()));
            }
            chart.setEntries(chartEntries);
            highest.setText(totals.isEmpty()
                    ? "Highest spending category: No expenses for this month"
                    : "Highest spending category: " + totals.get(0).category()
                    + " (" + UiSupport.money(totals.get(0).amount()) + ")");
        } catch (java.time.DateTimeException exception) {
            JOptionPane.showMessageDialog(this, "Enter a month in YYYY-MM format.",
                    "Invalid month", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Could not load report", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JLabel metricLabel() {
        JLabel label = new JLabel("$0.00");
        label.setFont(UiSupport.font(22, true));
        label.setForeground(UiSupport.NAVY);
        return label;
    }

    private JPanel metric(String title, JLabel value, Color accent) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(14, 16, 14, 12)));
        JLabel heading = new JLabel(title);
        heading.setForeground(UiSupport.MUTED);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    private record ChartEntry(String category, BigDecimal amount) {
    }

    private static final class CategoryChart extends JPanel {
        private List<ChartEntry> entries = List.of();

        private CategoryChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(320, 220));
        }

        private void setEntries(List<ChartEntry> entries) {
            this.entries = List.copyOf(entries);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 18;
            int top = 32;
            int width = Math.max(100, getWidth() - left - 22);
            int rowHeight = 24;
            BigDecimal max = entries.stream().map(ChartEntry::amount)
                    .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            for (int i = 0; i < entries.size(); i++) {
                ChartEntry entry = entries.get(i);
                int y = top + i * rowHeight;
                if (y + rowHeight > getHeight()) {
                    break;
                }
                g.setColor(UiSupport.NAVY);
                g.drawString(entry.category(), left, y + 13);
                int barX = left + 98;
                int barWidth = width - 104;
                if (max.signum() > 0) {
                    int filled = entry.amount().multiply(BigDecimal.valueOf(barWidth))
                            .divide(max, 0, java.math.RoundingMode.HALF_UP).intValue();
                    g.setColor(new Color(229, 235, 248));
                    g.fillRoundRect(barX, y, barWidth, 14, 8, 8);
                    g.setColor(UiSupport.BLUE);
                    g.fillRoundRect(barX, y, Math.max(3, filled), 14, 8, 8);
                }
            }
            if (entries.isEmpty()) {
                g.setColor(UiSupport.MUTED);
                g.drawString("No expense data for this month.", left, top + 10);
            }
            g.dispose();
        }
    }
}
