package com.smartspend.ui;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

final class UiSupport {
    static final Color NAVY = new Color(24, 39, 67);
    static final Color BLUE = new Color(54, 105, 220);
    static final Color GREEN = new Color(27, 145, 105);
    static final Color RED = new Color(200, 74, 74);
    static final Color MUTED = new Color(105, 116, 135);
    static final Color BACKGROUND = new Color(246, 248, 252);
    static final String[] INCOME_CATEGORIES = {"Salary", "Scholarship", "Freelancing", "Other income"};
    static final String[] EXPENSE_CATEGORIES = {
            "Food", "Travel", "Shopping", "Education", "Bills", "Health", "Entertainment", "Other expense"
    };

    private UiSupport() {
    }

    static String money(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount == null ? BigDecimal.ZERO : amount);
    }

    static Font font(int size, boolean bold) {
        return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size);
    }
}
