package com.finance;

import com.finance.dao.FileStorage;
import com.finance.model.Wallet;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.service.ReportService;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class IntegrationTest {

    private FileStorage fileStorage;
    private ReportService reportService;
    private Path testDir;

    @Before
    public void setUp() throws Exception {
        testDir = Files.createTempDirectory("finance_test");
        fileStorage = new FileStorage(testDir.toString());
        fileStorage.ensureDirectories();
        reportService = new ReportService(fileStorage);
    }

    @After
    public void tearDown() {
        File dir = testDir.toFile();
        if (dir.exists()) {
            for (File f : dir.listFiles()) {
                f.delete();
            }
            dir.delete();
        }
    }

    @Test
    public void testExportAndImportCsv() {
        Wallet wallet = new Wallet("tester");
        Category food = new Category("Еда");
        wallet.addCategory(food);
        wallet.addOperation(new Expense(food, new BigDecimal("150.00"), LocalDate.of(2023, 10, 1)));

        Path exportPath = testDir.resolve("report.csv");
        
        // 1. Экспорт
        reportService.export(wallet, exportPath.toString());
        assertTrue(Files.exists(exportPath));

        // 2. Импорт в новый пустой кошелёк
        Wallet importedWallet = new Wallet("tester2");
        int importedCount = reportService.importFile(importedWallet, exportPath.toString());
        
        assertEquals(1, importedCount);
        assertEquals(1, importedWallet.getOperations().size());
        assertEquals(new BigDecimal("150.00"), importedWallet.getTotalExpense());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testImportMissingFile() {
        reportService.importFile(new Wallet("test"), testDir.resolve("missing.csv").toString());
    }
}