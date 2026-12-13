package com.smartspend.ui;

import com.smartspend.dao.UserDAO;
import com.smartspend.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

public final class LoginFrame extends JFrame {
    private final UserDAO users = new UserDAO();
    private final JTextField email = new JTextField();
    private final JPasswordField password = new JPasswordField();

    public LoginFrame() {
        super("SmartSpend | Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 390);
        setMinimumSize(new Dimension(400, 360));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiSupport.BACKGROUND);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(34, 38, 30, 38));

        JLabel title = new JLabel("SmartSpend");
        title.setFont(UiSupport.font(28, true));
        title.setForeground(UiSupport.NAVY);
        JLabel subtitle = new JLabel("Your money, clearly managed");
        subtitle.setForeground(UiSupport.MUTED);
        JPanel headings = new JPanel(new GridLayout(2, 1, 0, 4));
        headings.setBackground(Color.WHITE);
        headings.add(title);
        headings.add(subtitle);
        content.add(headings, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(4, 1, 0, 6));
        fields.setBackground(Color.WHITE);
        fields.add(label("Email address"));
        fields.add(email);
        fields.add(label("Password"));
        fields.add(password);
        content.add(fields, BorderLayout.CENTER);

        JButton signIn = new JButton("Sign in");
        signIn.setBackground(UiSupport.BLUE);
        signIn.setForeground(Color.WHITE);
        signIn.addActionListener(event -> signIn());
        JButton register = new JButton("Create an account");
        register.addActionListener(event -> register());
        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 8));
        actions.setBackground(Color.WHITE);
        actions.add(signIn);
        actions.add(register);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(signIn);
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UiSupport.NAVY);
        return label;
    }

    private void signIn() {
        char[] secret = password.getPassword();
        try {
            var user = users.authenticate(email.getText(), secret);
            if (user.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email or password is incorrect.", "Sign in failed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            openDashboard(user.get());
        } catch (SQLException | GeneralSecurityException exception) {
            showError(exception);
        } finally {
            java.util.Arrays.fill(secret, '\0');
            password.setText("");
        }
    }

    private void register() {
        JTextField name = new JTextField();
        JTextField registerEmail = new JTextField();
        JPasswordField registerPassword = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();
        Object[] fields = {
                "Name", name,
                "Email address", registerEmail,
                "Password (at least 8 characters)", registerPassword,
                "Confirm password", confirmPassword
        };
        int answer = JOptionPane.showConfirmDialog(this, fields, "Create your SmartSpend account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        char[] secret = registerPassword.getPassword();
        char[] confirmation = confirmPassword.getPassword();
        try {
            String accountName = name.getText().trim();
            String accountEmail = registerEmail.getText().trim();
            if (accountName.isBlank() || accountEmail.isBlank() || !accountEmail.contains("@")) {
                throw new IllegalArgumentException("Enter a name and a valid email address.");
            }
            if (secret.length < 8) {
                throw new IllegalArgumentException("Choose a password with at least 8 characters.");
            }
            if (!java.util.Arrays.equals(secret, confirmation)) {
                throw new IllegalArgumentException("The passwords do not match.");
            }
            User user = users.register(accountName, accountEmail, secret);
            openDashboard(user);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Check your details",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException exception) {
            if ("23000".equals(exception.getSQLState())) {
                JOptionPane.showMessageDialog(this, "An account with that email already exists.",
                        "Registration failed", JOptionPane.WARNING_MESSAGE);
            } else {
                showError(exception);
            }
        } catch (GeneralSecurityException exception) {
            showError(exception);
        } finally {
            java.util.Arrays.fill(secret, '\0');
            java.util.Arrays.fill(confirmation, '\0');
        }
    }

    private void openDashboard(User user) {
        new MainFrame(user).setVisible(true);
        dispose();
    }

    private void showError(Exception exception) {
        JOptionPane.showMessageDialog(this,
                "SmartSpend could not complete the request.\n" + exception.getMessage()
                        + "\n\nCheck that MySQL is running and database/schema.sql has been applied.",
                "SmartSpend error", JOptionPane.ERROR_MESSAGE);
    }
}
