package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Income extends Operation {

    public static final String TYPE = "income";

    public Income(Category category, BigDecimal amount, LocalDate date) {
        super(category, amount, date);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}