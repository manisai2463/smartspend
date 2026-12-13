package com.smartspend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(
        int id,
        int userId,
        String type,
        String category,
        BigDecimal amount,
        String description,
        LocalDate date) {
}
