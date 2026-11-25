package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense extends Operation {

    public static final String TYPE = "expense";

    public Expense(Category category, BigDecimal amount, LocalDate date) {
        super(category, amount, date);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}