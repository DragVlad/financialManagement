package com.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.finance.model.Budget;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Wallet;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTest {

  private Wallet wallet;
  private Category food;
  private Category salary;

  @BeforeEach
  void setUp() {
    wallet = new Wallet("alice");
    food = new Category("Еда");
    salary = new Category("Зарплата");
    wallet.addCategory(food);
    wallet.addCategory(salary);
  }

  @Test
  void testTotalIncomeAndExpense() {
    wallet.addOperation(new Income(salary, new BigDecimal("5000.00"), LocalDate.now()));
    wallet.addOperation(new Expense(food, new BigDecimal("1500.00"), LocalDate.now()));

    assertEquals(new BigDecimal("5000.00"), wallet.getTotalIncome());
    assertEquals(new BigDecimal("1500.00"), wallet.getTotalExpense());
    assertEquals(new BigDecimal("3500.00"), wallet.getBalance());
  }

  @Test
  void testCategoryTotals() {
    wallet.addOperation(new Expense(food, new BigDecimal("100.00"), LocalDate.now()));
    wallet.addOperation(new Expense(food, new BigDecimal("200.00"), LocalDate.now()));

    assertEquals(new BigDecimal("300.00"), wallet.getExpenseByCategory(food));
  }

  @Test
  void testBudgetRemainders() {
    wallet.setBudget(new Budget(food, new BigDecimal("1000.00")));
    wallet.addOperation(new Expense(food, new BigDecimal("300.00"), LocalDate.now()));

    Budget budget = wallet.findBudget("Еда");
    BigDecimal remainder = budget.getLimit().subtract(wallet.getExpenseByCategory(food));
    assertEquals(new BigDecimal("700.00"), remainder);
  }
}
