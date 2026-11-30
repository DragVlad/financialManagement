package com.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.dao.FileStorage;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Wallet;
import com.finance.service.ReportService;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegrationTest {

  private FileStorage fileStorage;
  private ReportService reportService;
  private Path testDir;

  @BeforeEach
  void setUp() throws IOException {
    testDir = Files.createTempDirectory("finance_test");
    fileStorage = new FileStorage(testDir.toString());
    fileStorage.ensureDirectories();
    reportService = new ReportService(fileStorage);
  }

  @AfterEach
  void tearDown() throws IOException {
    if (testDir == null || !Files.exists(testDir)) {
      return;
    }
    try (Stream<Path> paths = Files.walk(testDir)) {
      paths.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
    }
  }

  @Test
  void testExportAndImportCsv() {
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

  @Test
  void testImportMissingFile() {
    Wallet wallet = new Wallet("test");
    String missing = testDir.resolve("missing.csv").toString();
    assertThrows(IllegalArgumentException.class, () -> reportService.importFile(wallet, missing));
  }
}
