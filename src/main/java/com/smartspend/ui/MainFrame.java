package com.smartspend.ui;

import com.smartspend.model.User;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

public final class MainFrame extends JFrame {
    private final DashboardPanel dashboard;
    private final TransactionsPanel transactions;
    private final BudgetsPanel budgets;
    private final ReportsPanel reports;

    public MainFrame(User user) {
        super("SmartSpend | Personal finance");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new java.awt.Dimension(850, 560));
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiSupport.NAVY);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel brand = new JLabel("SmartSpend");
        brand.setFont(UiSupport.font(20, true));
        brand.setForeground(Color.WHITE);
        JLabel greeting = new JLabel("Welcome, " + user.name());
        greeting.setForeground(Color.WHITE);
        javax.swing.JButton logout = new javax.swing.JButton("Log out");
        logout.addActionListener(event -> {
            int choice = JOptionPane.showConfirmDialog(this, "Log out of SmartSpend?", "Log out",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(greeting);
        right.add(logout);
        header.add(brand, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        dashboard = new DashboardPanel(user);
        transactions = new TransactionsPanel(user);
        budgets = new BudgetsPanel(user);
        reports = new ReportsPanel(user);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Overview", dashboard);
        tabs.addTab("Transactions", transactions);
        tabs.addTab("Budgets", budgets);
        tabs.addTab("Reports", reports);
        tabs.addChangeListener(event -> refreshSelected(tabs.getSelectedIndex()));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        dashboard.refresh();
    }

    private void refreshSelected(int index) {
        switch (index) {
            case 0 -> dashboard.refresh();
            case 1 -> transactions.refresh();
            case 2 -> budgets.refresh();
            case 3 -> reports.refresh();
            default -> throw new IllegalArgumentException("Unknown tab: " + index);
        }
    }
}
