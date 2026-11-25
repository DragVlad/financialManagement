package com.finance.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtil {

    private MoneyUtil() {
    }

    public static BigDecimal parse(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Сумма не указана");
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Сумма не указана");
        }
        BigDecimal value;
        try {
            value = new BigDecimal(trimmed);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректная сумма: " + raw);
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Сумма не может быть отрицательной: " + raw);
        }
        return normalize(value);
    }

    public static BigDecimal parsePositive(String raw) {
        BigDecimal value = parse(raw);
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля: " + raw);
        }
        return value;
    }

    public static BigDecimal normalize(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        return normalize(value).toPlainString();
    }
}