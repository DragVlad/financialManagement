package com.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.model.Category;
import com.finance.model.Wallet;
import com.finance.service.ValidationService;
import com.finance.service.WalletService;
import com.finance.util.MoneyUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceTest {

  private WalletService walletService;
  private ValidationService validationService;
  private Wallet wallet;

  @BeforeEach
  void setUp() {
    validationService = new ValidationService();
    walletService = new WalletService(validationService);
    wallet = new Wallet("test_user");
  }

  @Test
  void testAddIncomeUnknownCategory() {
    assertThrows(
        IllegalArgumentException.class,
        () -> walletService.addIncome(wallet, "Неизвестная", "100", LocalDate.now()));
  }

  @Test
  void testAddCategoryAndBudget() {
    walletService.addCategory(wallet, "Еда");
    walletService.setBudget(wallet, "Еда", "4000");

    assertTrue(wallet.hasCategory("Еда"));
    assertEquals(new BigDecimal("4000.00"), wallet.findBudget("Еда").getLimit());
  }

  @Test
  void testDeleteCategoryWithOperations() {
    walletService.addCategory(wallet, "Еда");
    walletService.addExpense(wallet, "Еда", "100", LocalDate.now());

    assertThrows(IllegalArgumentException.class, () -> walletService.deleteCategory(wallet, "Еда"));
  }

  @Test
  void testTotalsByCategories() {
    walletService.addCategory(wallet, "Еда");
    walletService.addCategory(wallet, "Транспорт");
    walletService.addExpense(wallet, "Еда", "100", LocalDate.now());
    walletService.addExpense(wallet, "Транспорт", "50", LocalDate.now());

    List<String> cats = Arrays.asList("Еда", "Транспорт");
    Map<Category, BigDecimal> totals = walletService.getExpenseTotalsByCategories(wallet, cats);

    assertEquals(new BigDecimal("100.00"), totals.get(wallet.findCategory("Еда")));
    assertEquals(new BigDecimal("50.00"), totals.get(wallet.findCategory("Транспорт")));
  }

  @Test
  void testAlertsOnExceedingBudget() {
    walletService.addCategory(wallet, "Еда");
    walletService.setBudget(wallet, "Еда", "1000");
    walletService.addExpense(wallet, "Еда", "1200", LocalDate.now());

    List<String> alerts = walletService.getAlerts(wallet);
    assertTrue(alerts.stream().anyMatch(a -> a.contains("Превышен бюджет")));
  }

  @Test
  void testMoneyUtilValidation() {
    assertEquals(new BigDecimal("100.50"), MoneyUtil.parsePositive("100.50"));

    IllegalArgumentException ex =
        assertThrows(IllegalArgumentException.class, () -> MoneyUtil.parsePositive("-100"));
    assertEquals("Сумма не может быть отрицательной: -100", ex.getMessage());
  }
}
