package com.finance.service;

import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Operation;
import com.finance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;

public class WalletService {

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
}