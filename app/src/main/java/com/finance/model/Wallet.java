package com.finance.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Wallet {

    private final String login;
    private final List<Operation> operations;
    private final List<Category> categories;
    private final Map<Category, Budget> budgets;

    public Wallet(String login) {
        this.login = login;
        this.operations = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.budgets = new LinkedHashMap<>();
    }

    public String getLogin() {
        return login;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public Map<Category, Budget> getBudgets() {
        return budgets;
    }

    public void addOperation(Operation operation) {
        operations.add(operation);
    }

    public void addCategory(Category category) {
        if (!categories.contains(category)) {
            categories.add(category);
        }
    }

    public boolean hasCategory(String name) {
        for (Category category : categories) {
            if (category.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public Category findCategory(String name) {
        for (Category category : categories) {
            if (category.getName().equals(name)) {
                return category;
            }
        }
        return null;
    }

    public boolean hasOperationsInCategory(Category category) {
        for (Operation operation : operations) {
            if (operation.getCategory().equals(category)) {
                return true;
            }
        }
        return false;
    }

    public void setBudget(Budget budget) {
        budgets.put(budget.getCategory(), budget);
    }

    public void removeBudget(Category category) {
        budgets.remove(category);
    }

    public Budget findBudget(String categoryName) {
        Category category = findCategory(categoryName);
        if (category == null) {
            return null;
        }
        return budgets.get(category);
    }

    public BigDecimal getTotalIncome() {
        BigDecimal total = BigDecimal.ZERO;
        for (Operation operation : operations) {
            if (operation instanceof Income) {
                total = total.add(operation.getAmount());
            }
        }
        return total;
    }

    public BigDecimal getTotalExpense() {
        BigDecimal total = BigDecimal.ZERO;
        for (Operation operation : operations) {
            if (operation instanceof Expense) {
                total = total.add(operation.getAmount());
            }
        }
        return total;
    }

    public BigDecimal getBalance() {
        return getTotalIncome().subtract(getTotalExpense());
    }

    public Map<Category, BigDecimal> getIncomeByCategory() {
        Map<Category, BigDecimal> result = new LinkedHashMap<>();
        for (Operation operation : operations) {
            if (operation instanceof Income) {
                Category category = operation.getCategory();
                BigDecimal current = result.get(category);
                if (current == null) {
                    current = BigDecimal.ZERO;
                }
                result.put(category, current.add(operation.getAmount()));
            }
        }
        return result;
    }

    public Map<Category, BigDecimal> getExpenseByCategory() {
        Map<Category, BigDecimal> result = new LinkedHashMap<>();
        for (Operation operation : operations) {
            if (operation instanceof Expense) {
                Category category = operation.getCategory();
                BigDecimal current = result.get(category);
                if (current == null) {
                    current = BigDecimal.ZERO;
                }
                result.put(category, current.add(operation.getAmount()));
            }
        }
        return result;
    }

    public BigDecimal getExpenseByCategory(Category category) {
        BigDecimal total = BigDecimal.ZERO;
        for (Operation operation : operations) {
            if (operation instanceof Expense && operation.getCategory().equals(category)) {
                total = total.add(operation.getAmount());
            }
        }
        return total;
    }

    public Map<Budget, BigDecimal> getBudgetRemainders() {
        Map<Budget, BigDecimal> result = new LinkedHashMap<>();
        for (Budget budget : budgets.values()) {
            BigDecimal spent = getExpenseByCategory(budget.getCategory());
            BigDecimal remainder = budget.getLimit().subtract(spent);
            result.put(budget, remainder);
        }
        return result;
    }
}