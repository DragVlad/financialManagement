package com.finance;

import com.finance.model.*;
import com.finance.service.ValidationService;
import com.finance.service.WalletService;
import com.finance.util.MoneyUtil;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ServiceTest {

    private WalletService walletService;
    private ValidationService validationService;
    private Wallet wallet;

    @Before
    public void setUp() {
        validationService = new ValidationService();
        walletService = new WalletService(validationService);
        wallet = new Wallet("test_user");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddIncomeUnknownCategory() {
        walletService.addIncome(wallet, "Неизвестная", "100", LocalDate.now());
    }

    @Test
    public void testAddCategoryAndBudget() {
        walletService.addCategory(wallet, "Еда");
        walletService.setBudget(wallet, "Еда", "4000");
        
        assertTrue(wallet.hasCategory("Еда"));
        assertEquals(new BigDecimal("4000.00"), wallet.findBudget("Еда").getLimit());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeleteCategoryWithOperations() {
        walletService.addCategory(wallet, "Еда");
        walletService.addExpense(wallet, "Еда", "100", LocalDate.now());
        walletService.deleteCategory(wallet, "Еда");
    }

    @Test
    public void testTotalsByCategories() {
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
    public void testAlertsOnExceedingBudget() {
        walletService.addCategory(wallet, "Еда");
        walletService.setBudget(wallet, "Еда", "1000");
        walletService.addExpense(wallet, "Еда", "1200", LocalDate.now());
        
        List<String> alerts = walletService.getAlerts(wallet);
        assertTrue(alerts.stream().anyMatch(a -> a.contains("Превышен бюджет")));
    }

    @Test
    public void testMoneyUtilValidation() {
        assertEquals(new BigDecimal("100.50"), MoneyUtil.parsePositive("100.50"));
        
        try {
            MoneyUtil.parsePositive("-100");
            fail("Должно было выбросить исключение");
        } catch (IllegalArgumentException e) {
            assertEquals("Сумма не может быть отрицательной: -100", e.getMessage());
        }
    }
}