package com.smartspend.model;

import java.math.BigDecimal;

public record BudgetSummary(String category, BigDecimal limit, BigDecimal spent) {
    public BigDecimal remaining() {
        return limit.subtract(spent);
    }
}
