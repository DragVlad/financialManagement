package com.finance.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Budget {

    private final Category category;
    private BigDecimal limit;

    public Budget(Category category, BigDecimal limit) {
        this.category = category;
        this.limit = limit;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    public void setLimit(BigDecimal limit) {
        this.limit = limit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Budget budget = (Budget) o;
        return Objects.equals(category, budget.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category);
    }

    @Override
    public String toString() {
        return "Budget{category=" + category + ", limit=" + limit + "}";
    }
}