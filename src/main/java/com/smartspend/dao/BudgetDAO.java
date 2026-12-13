package com.smartspend.dao;

import com.smartspend.db.DBConnection;
import com.smartspend.model.BudgetSummary;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class BudgetDAO {
    public void save(int userId, String category, BigDecimal limit, int month, int year) throws SQLException {
        String sql = "INSERT INTO budgets (user_id, category, monthly_limit, month, year) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE monthly_limit = VALUES(monthly_limit)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, category);
            statement.setBigDecimal(3, limit);
            statement.setInt(4, month);
            statement.setInt(5, year);
            statement.executeUpdate();
        }
    }

    public List<BudgetSummary> findForMonth(int userId, int month, int year) throws SQLException {
        String sql = "SELECT b.category, b.monthly_limit, "
                + "COALESCE(SUM(t.amount), 0) AS spent "
                + "FROM budgets b LEFT JOIN transactions t ON t.user_id = b.user_id "
                + "AND t.category = b.category AND t.type = 'EXPENSE' "
                + "AND t.transaction_date >= ? AND t.transaction_date < ? "
                + "WHERE b.user_id = ? AND b.month = ? AND b.year = ? "
                + "GROUP BY b.budget_id, b.category, b.monthly_limit ORDER BY b.category";
        LocalDate from = LocalDate.of(year, month, 1);
        List<BudgetSummary> budgets = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(from.plusMonths(1)));
            statement.setInt(3, userId);
            statement.setInt(4, month);
            statement.setInt(5, year);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    budgets.add(new BudgetSummary(
                            result.getString("category"),
                            result.getBigDecimal("monthly_limit"),
                            result.getBigDecimal("spent")));
                }
            }
        }
        return budgets;
    }
}
