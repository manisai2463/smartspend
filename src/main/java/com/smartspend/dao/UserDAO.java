package com.smartspend.dao;

import com.smartspend.db.DBConnection;
import com.smartspend.model.User;

import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

public final class UserDAO {
    public User register(String name, String email, char[] password)
            throws SQLException, GeneralSecurityException {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name.trim());
            statement.setString(2, normalizedEmail);
            statement.setString(3, PasswordHasher.hash(password));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The user account was created but its ID could not be read.");
                }
                return new User(keys.getInt(1), name.trim(), normalizedEmail);
            }
        }
    }

    public Optional<User> authenticate(String email, char[] password)
            throws SQLException, GeneralSecurityException {
        String sql = "SELECT user_id, name, email, password FROM users WHERE email = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase(Locale.ROOT));
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !PasswordHasher.verify(password, result.getString("password"))) {
                    return Optional.empty();
                }
                return Optional.of(new User(
                        result.getInt("user_id"),
                        result.getString("name"),
                        result.getString("email")));
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
            statement.setString(1, email.trim().toLowerCase(Locale.ROOT));
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
