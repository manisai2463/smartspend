package com.smartspend;

import com.smartspend.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                System.err.println("Could not apply the system look and feel: " + exception.getMessage());
            }
            new LoginFrame().setVisible(true);
        });
    }
}
