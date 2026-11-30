package com.finance.service;

import com.finance.model.Budget;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Operation;
import com.finance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WalletService {

    private static final BigDecimal EIGHTY_PERCENT = new BigDecimal("0.8");

    private final ValidationService validationService;

    public WalletService(ValidationService validationService) {
        this.validationService = validationService;
    }

    public Operation addIncome(Wallet wallet, String categoryName, String amountRaw, LocalDate date) {
        validationService.requireKnownCategory(wallet, categoryName);
        BigDecimal amount = validationService.requireAmount(amountRaw);
        Category category = wallet.findCategory(categoryName);
        Income income = new Income(category, amount, date);
        wallet.addOperation(income);
        return income;
    }

    public Operation addExpense(Wallet wallet, String categoryName, String amountRaw, LocalDate date) {
        validationService.requireKnownCategory(wallet, categoryName);
        BigDecimal amount = validationService.requireAmount(amountRaw);
        Category category = wallet.findCategory(categoryName);
        Expense expense = new Expense(category, amount, date);
        wallet.addOperation(expense);
        return expense;
    }

    public Category addCategory(Wallet wallet, String name) {
        validationService.requireCategoryName(name);
        if (wallet.hasCategory(name)) {
            throw new IllegalArgumentException("Категория уже существует: " + name);
        }
        Category category = new Category(name);
        wallet.addCategory(category);
        return category;
    }

    public void deleteCategory(Wallet wallet, String name) {
        validationService.requireCategoryName(name);
        Category category = wallet.findCategory(name);
        if (category == null) {
            throw new IllegalArgumentException("Неизвестная категория: " + name);
        }
        if (wallet.hasOperationsInCategory(category)) {
            throw new IllegalArgumentException("Нельзя удалить категорию с операциями: " + name);
        }
        wallet.getCategories().remove(category);
        wallet.removeBudget(category);
    }

    public Budget setBudget(Wallet wallet, String categoryName, String limitRaw) {
        validationService.requireKnownCategory(wallet, categoryName);
        BigDecimal limit = validationService.requireLimit(limitRaw);
        Category category = wallet.findCategory(categoryName);
        Budget budget = new Budget(category, limit);
        wallet.setBudget(budget);
        return budget;
    }

    public Budget editBudget(Wallet wallet, String categoryName, String limitRaw) {
        validationService.requireKnownCategory(wallet, categoryName);
        Budget budget = wallet.findBudget(categoryName);
        if (budget == null) {
            throw new IllegalArgumentException("Бюджет не найден для категории: " + categoryName);
        }
        BigDecimal limit = validationService.requireLimit(limitRaw);
        budget.setLimit(limit);
        return budget;
    }

    public BigDecimal getTotalIncome(Wallet wallet) {
        return wallet.getTotalIncome();
    }

    public BigDecimal getTotalExpense(Wallet wallet) {
        return wallet.getTotalExpense();
    }

    public BigDecimal getBalance(Wallet wallet) {
        return wallet.getBalance();
    }

    public Map<Category, BigDecimal> getIncomeByCategory(Wallet wallet) {
        return wallet.getIncomeByCategory();
    }

    public Map<Category, BigDecimal> getExpenseByCategory(Wallet wallet) {
        return wallet.getExpenseByCategory();
    }

    public Map<Budget, BigDecimal> getBudgetRemainders(Wallet wallet) {
        return wallet.getBudgetRemainders();
    }

    public Map<Category, BigDecimal> getExpenseTotalsByCategories(Wallet wallet, List<String> categoryNames) {
        return getTotalsByType(wallet, categoryNames, true, null, null);
    }

    public Map<Category, BigDecimal> getIncomeTotalsByCategories(Wallet wallet, List<String> categoryNames) {
        return getTotalsByType(wallet, categoryNames, false, null, null);
    }

    public Map<Category, BigDecimal> getExpenseTotalsByCategoriesAndPeriod(Wallet wallet,
                                                                          List<String> categoryNames,
                                                                          LocalDate from,
                                                                          LocalDate to) {
        return getTotalsByType(wallet, categoryNames, true, from, to);
    }

    private Map<Category, BigDecimal> getTotalsByType(Wallet wallet, List<String> categoryNames,
                                                      boolean expense, LocalDate from, LocalDate to) {
        Map<Category, BigDecimal> result = new LinkedHashMap<>();
        List<String> missing = new ArrayList<>();
        for (String name : categoryNames) {
            if (wallet.findCategory(name) == null) {
                missing.add(name);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Категории не найдены: " + String.join(", ", missing));
        }
        for (String name : categoryNames) {
            Category category = wallet.findCategory(name);
            BigDecimal total = BigDecimal.ZERO;
            for (Operation op : wallet.getOperations()) {
                boolean typeMatches = expense ? op instanceof Expense : op instanceof Income;
                if (!typeMatches || !op.getCategory().equals(category)) {
                    continue;
                }
                if (from != null && op.getDate().isBefore(from)) {
                    continue;
                }
                if (to != null && op.getDate().isAfter(to)) {
                    continue;
                }
                total = total.add(op.getAmount());
            }
            result.put(category, total);
        }
        return result;
    }

    public List<String> getAlerts(Wallet wallet) {
        List<String> alerts = new ArrayList<>();
        if (wallet.getTotalExpense().compareTo(wallet.getTotalIncome()) > 0) {
            alerts.add("Внимание: расходы превышают доходы");
        }
        for (Budget budget : wallet.getBudgets().values()) {
            BigDecimal spent = wallet.getExpenseByCategory(budget.getCategory());
            BigDecimal limit = budget.getLimit();
            if (spent.compareTo(limit) > 0) {
                alerts.add("Превышен бюджет по категории " + budget.getCategory().getName());
            } else {
                BigDecimal threshold = limit.multiply(EIGHTY_PERCENT);
                if (spent.compareTo(threshold) >= 0) {
                    alerts.add("Израсходовано 80% бюджета по категории " + budget.getCategory().getName());
                }
            }
        }
        if (wallet.getBalance().compareTo(BigDecimal.ZERO) == 0) {
            alerts.add("Баланс равен нулю");
        }
        return alerts;
    }
}