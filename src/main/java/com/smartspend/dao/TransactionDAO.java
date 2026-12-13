package com.smartspend.dao;

import com.smartspend.db.DBConnection;
import com.smartspend.model.Transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class TransactionDAO {
    public List<Transaction> findAll(int userId, String search) throws SQLException {
        String sql = "SELECT transaction_id, user_id, type, category, amount, description, transaction_date "
                + "FROM transactions WHERE user_id = ? AND "
                + "(? = '' OR category LIKE ? OR description LIKE ? OR CAST(transaction_date AS CHAR) LIKE ?) "
                + "ORDER BY transaction_date DESC, transaction_id DESC";
        String term = search == null ? "" : search.trim();
        String pattern = "%" + term + "%";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, term);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            statement.setString(5, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    transactions.add(map(result));
                }
            }
        }
        return transactions;
    }

    public List<Transaction> findRecent(int userId, int limit) throws SQLException {
        String sql = "SELECT transaction_id, user_id, type, category, amount, description, transaction_date "
                + "FROM transactions WHERE user_id = ? ORDER BY transaction_date DESC, transaction_id DESC LIMIT ?";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, limit);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    transactions.add(map(result));
                }
            }
        }
        return transactions;
    }

    public void save(Transaction transaction) throws SQLException {
        if (transaction.id() == 0) {
            String sql = "INSERT INTO transactions "
                    + "(user_id, type, category, amount, description, transaction_date) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, transaction, false);
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE transactions SET type = ?, category = ?, amount = ?, description = ?, "
                    + "transaction_date = ? WHERE transaction_id = ? AND user_id = ?";
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, transaction.type());
                statement.setString(2, transaction.category());
                statement.setBigDecimal(3, transaction.amount());
                statement.setString(4, transaction.description());
                statement.setDate(5, Date.valueOf(transaction.date()));
                statement.setInt(6, transaction.id());
                statement.setInt(7, transaction.userId());
                statement.executeUpdate();
            }
        }
    }

    public boolean delete(int transactionId, int userId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM transactions WHERE transaction_id = ? AND user_id = ?")) {
            statement.setInt(1, transactionId);
            statement.setInt(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    public BigDecimal total(int userId, String type, LocalDate from, LocalDate until) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions "
                + "WHERE user_id = ? AND type = ? AND transaction_date >= ? AND transaction_date < ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, type);
            statement.setDate(3, Date.valueOf(from));
            statement.setDate(4, Date.valueOf(until));
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBigDecimal(1);
            }
        }
    }

    public List<CategoryTotal> expenseTotalsByCategory(int userId, LocalDate from, LocalDate until)
            throws SQLException {
        String sql = "SELECT category, SUM(amount) AS total FROM transactions "
                + "WHERE user_id = ? AND type = 'EXPENSE' AND transaction_date >= ? AND transaction_date < ? "
                + "GROUP BY category ORDER BY total DESC";
        List<CategoryTotal> totals = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(from));
            statement.setDate(3, Date.valueOf(until));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    totals.add(new CategoryTotal(result.getString("category"), result.getBigDecimal("total")));
                }
            }
        }
        return totals;
    }

    private static void bind(PreparedStatement statement, Transaction transaction, boolean update) throws SQLException {
        int offset = update ? 0 : 1;
        if (!update) {
            statement.setInt(1, transaction.userId());
        }
        statement.setString(1 + offset, transaction.type());
        statement.setString(2 + offset, transaction.category());
        statement.setBigDecimal(3 + offset, transaction.amount());
        statement.setString(4 + offset, transaction.description());
        statement.setDate(5 + offset, Date.valueOf(transaction.date()));
    }

    private static Transaction map(ResultSet result) throws SQLException {
        return new Transaction(
                result.getInt("transaction_id"),
                result.getInt("user_id"),
                result.getString("type"),
                result.getString("category"),
                result.getBigDecimal("amount"),
                result.getString("description"),
                result.getDate("transaction_date").toLocalDate());
    }

    public record CategoryTotal(String category, BigDecimal amount) {
    }
}
