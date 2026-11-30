package com.finance;

import com.finance.model.*;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class ModelTest {

    private Wallet wallet;
    private Category food;
    private Category salary;

    @Before
    public void setUp() {
        wallet = new Wallet("alice");
        food = new Category("Еда");
        salary = new Category("Зарплата");
        wallet.addCategory(food);
        wallet.addCategory(salary);
    }

    @Test
    public void testTotalIncomeAndExpense() {
        wallet.addOperation(new Income(salary, new BigDecimal("5000.00"), LocalDate.now()));
        wallet.addOperation(new Expense(food, new BigDecimal("1500.00"), LocalDate.now()));
        
        assertEquals(new BigDecimal("5000.00"), wallet.getTotalIncome());
        assertEquals(new BigDecimal("1500.00"), wallet.getTotalExpense());
        assertEquals(new BigDecimal("3500.00"), wallet.getBalance());
    }

    @Test
    public void testCategoryTotals() {
        wallet.addOperation(new Expense(food, new BigDecimal("100.00"), LocalDate.now()));
        wallet.addOperation(new Expense(food, new BigDecimal("200.00"), LocalDate.now()));
        
        assertEquals(new BigDecimal("300.00"), wallet.getExpenseByCategory(food));
    }

    @Test
    public void testBudgetRemainders() {
        wallet.setBudget(new Budget(food, new BigDecimal("1000.00")));
        wallet.addOperation(new Expense(food, new BigDecimal("300.00"), LocalDate.now()));
        
        Budget budget = wallet.findBudget("Еда");
        BigDecimal remainder = budget.getLimit().subtract(wallet.getExpenseByCategory(food));
        assertEquals(new BigDecimal("700.00"), remainder);
    }
}