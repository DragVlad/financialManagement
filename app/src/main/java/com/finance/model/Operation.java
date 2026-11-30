package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public abstract class Operation {

    private final Category category;
    private final BigDecimal amount;
    private final LocalDate date;

    protected Operation(Category category, BigDecimal amount, LocalDate date) {
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public abstract String getType();

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Operation operation = (Operation) o;
        return Objects.equals(getType(), operation.getType())
                && Objects.equals(category, operation.category)
                && Objects.equals(amount, operation.amount)
                && Objects.equals(date, operation.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getType(), category, amount, date);
    }

    @Override
    public String toString() {
        return getType() + "{category=" + category + ", amount=" + amount + ", date=" + date + "}";
    }
}