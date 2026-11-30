package com.finance.cli;

import com.finance.dao.UserDaoImpl;
import com.finance.dao.WalletDaoImpl;
import com.finance.model.Category;
import com.finance.model.Wallet;
import com.finance.service.AuthService;
import com.finance.service.ReportService;
import com.finance.service.TransferService;
import com.finance.service.WalletService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ConsoleApp {

    private final AuthService authService;
    private final WalletService walletService;
    private final TransferService transferService;
    private final ReportService reportService;
    private final UserDaoImpl userDao;
    private final WalletDaoImpl walletDao;
    private final OutputFormatter formatter;
    private final CommandParser parser;
    private final BufferedReader reader;
    private final PrintStream out;

    private boolean running;

    public ConsoleApp(AuthService authService,
                      WalletService walletService,
                      TransferService transferService,
                      ReportService reportService,
                      UserDaoImpl userDao,
                      WalletDaoImpl walletDao,
                      OutputFormatter formatter,
                      CommandParser parser,
                      InputStream in,
                      PrintStream out) {
        this.authService = authService;
        this.walletService = walletService;
        this.transferService = transferService;
        this.reportService = reportService;
        this.userDao = userDao;
        this.walletDao = walletDao;
        this.formatter = formatter;
        this.parser = parser;
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
        this.running = true;
    }

    public void start() {
        out.println("Finance CLI. Введите help для списка команд.");
        while (running) {
            out.print("> ");
            out.flush();
            String line;
            try {
                line = reader.readLine();
            } catch (IOException e) {
                out.println(formatter.formatError("Ошибка чтения ввода"));
                break;
            }
            if (line == null) {
                break;
            }
            try {
                handle(line);
            } catch (IllegalArgumentException e) {
                out.println(formatter.formatError(e.getMessage()));
            }
        }
        saveAll();
    }

    private void saveAll() {
        userDao.persistAll();
        walletDao.persistAll();
    }

    private void handle(String line) {
        Command command = parser.parse(line);
        switch (command) {
            case HELP:
                out.println(formatter.formatHelp());
                break;
            case REGISTER:
                handleRegister();
                break;
            case LOGIN:
                handleLogin();
                break;
            case LOGOUT:
                handleLogout();
                break;
            case ADD_INCOME:
                handleAddIncome();
                break;
            case ADD_EXPENSE:
                handleAddExpense();
                break;
            case ADD_CATEGORY:
                handleAddCategory();
                break;
            case SET_BUDGET:
                handleSetBudget();
                break;
            case EDIT_BUDGET:
                handleEditBudget();
                break;
            case DELETE_CATEGORY:
                handleDeleteCategory();
                break;
            case BUDGETS:
                handleBudgets();
                break;
            case SUMMARY:
                handleSummary();
                break;
            case CATEGORY_TOTALS:
                handleCategoryTotals();
                break;
            case TOTAL_BY:
                handleTotalBy();
                break;
            case BUDGET_STATUS:
                handleBudgetStatus();
                break;
            case TRANSFER:
                handleTransfer();
                break;
            case EXPORT:
                handleExport();
                break;
            case IMPORT:
                handleImport();
                break;
            case EXIT:
                running = false;
                out.println(formatter.formatMessage("До свидания"));
                break;
            case UNKNOWN:
                throw new IllegalArgumentException("Неизвестная команда. Введите help");
            default:
                throw new IllegalArgumentException("Команда пока не реализована: " + command.getToken());
        }
    }

    private void handleRegister() {
        parser.requireArgCount(2);
        authService.register(parser.getArg(0), parser.getArg(1));
        out.println(formatter.formatMessage("Пользователь зарегистрирован: " + parser.getArg(0)));
    }

    private void handleLogin() {
        parser.requireArgCount(2);
        authService.login(parser.getArg(0), parser.getArg(1));
        out.println(formatter.formatMessage("Вы вошли как " + authService.getCurrentUser().getLogin()));
    }

    private void handleLogout() {
        if (!authService.isAuthenticated()) {
            throw new IllegalArgumentException("Вы не авторизованы");
        }
        authService.logout();
        out.println(formatter.formatMessage("Вы вышли из системы"));
    }

    private void handleAddIncome() {
        requireAuthenticated();
        parser.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.addIncome(wallet, parser.getArg(0), parser.getArg(1), LocalDate.now());
        out.println(formatter.formatMessage("Доход добавлен: " + parser.getArg(0) + " " + parser.getArg(1)));
        printAlerts(wallet);
    }

    private void handleAddExpense() {
        requireAuthenticated();
        parser.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.addExpense(wallet, parser.getArg(0), parser.getArg(1), LocalDate.now());
        out.println(formatter.formatMessage("Расход добавлен: " + parser.getArg(0) + " " + parser.getArg(1)));
        printAlerts(wallet);
    }

    private void handleAddCategory() {
        requireAuthenticated();
        parser.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        walletService.addCategory(wallet, parser.getArg(0));
        out.println(formatter.formatMessage("Категория создана: " + parser.getArg(0)));
    }

    private void handleSetBudget() {
        requireAuthenticated();
        parser.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.setBudget(wallet, parser.getArg(0), parser.getArg(1));
        out.println(formatter.formatMessage("Бюджет установлен: " + parser.getArg(0) + " " + parser.getArg(1)));
    }

    private void handleEditBudget() {
        requireAuthenticated();
        parser.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.editBudget(wallet, parser.getArg(0), parser.getArg(1));
        out.println(formatter.formatMessage("Бюджет изменён: " + parser.getArg(0) + " " + parser.getArg(1)));
    }

    private void handleDeleteCategory() {
        requireAuthenticated();
        parser.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        walletService.deleteCategory(wallet, parser.getArg(0));
        out.println(formatter.formatMessage("Категория удалена: " + parser.getArg(0)));
    }

    private void handleBudgets() {
        requireAuthenticated();
        Wallet wallet = authService.getCurrentWallet();
        out.println(formatter.formatBudgetStatus(wallet.getBudgetRemainders()));
    }

    private void handleSummary() {
        requireAuthenticated();
        Wallet wallet = authService.getCurrentWallet();
        out.println(formatter.formatIncomeTotal(walletService.getTotalIncome(wallet)));
        out.println(formatter.formatCategoryTotals("Доходы по категориям:",
                walletService.getIncomeByCategory(wallet)));
        out.println(formatter.formatExpenseTotal(walletService.getTotalExpense(wallet)));
        out.println(formatter.formatBudgetStatus(walletService.getBudgetRemainders(wallet)));
    }

    private void handleCategoryTotals() {
        requireAuthenticated();
        Wallet wallet = authService.getCurrentWallet();
        out.println(formatter.formatCategoryTotals("Доходы по категориям:",
                walletService.getIncomeByCategory(wallet)));
        out.println(formatter.formatCategoryTotals("Расходы по категориям:",
                walletService.getExpenseByCategory(wallet)));
    }

    private void handleTotalBy() {
        requireAuthenticated();
        parser.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        List<String> names = parser.parseCategoryList(parser.getArg(0));
        Map<Category, BigDecimal> totals = walletService.getTotalsByCategories(wallet, names);
        BigDecimal sum = BigDecimal.ZERO;
        for (Map.Entry<Category, BigDecimal> entry : totals.entrySet()) {
            out.println("  " + entry.getKey().getName() + ": " + formatter.formatMoney(entry.getValue()));
            sum = sum.add(entry.getValue());
        }
        out.println("Итого: " + formatter.formatMoney(sum));
    }

    private void handleBudgetStatus() {
        requireAuthenticated();
        Wallet wallet = authService.getCurrentWallet();
        out.println(formatter.formatBudgetStatus(walletService.getBudgetRemainders(wallet)));
    }

    private void handleTransfer() {
        requireAuthenticated();
        parser.requireArgCount(3);
        Wallet wallet = authService.getCurrentWallet();
        transferService.transfer(wallet, parser.getArg(0), parser.getArg(1),
                parser.getArg(2), LocalDate.now());
        out.println(formatter.formatMessage("Перевод выполнен: " + parser.getArg(1)
                + " -> " + parser.getArg(0) + " (" + parser.getArg(2) + ")"));
    }

    private void handleExport() {
        requireAuthenticated();
        parser.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        reportService.export(wallet, parser.getArg(0));
        out.println(formatter.formatMessage("Экспорт выполнен: " + parser.getArg(0)));
    }

    private void handleImport() {
        requireAuthenticated();
        parser.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        int count = reportService.importFile(wallet, parser.getArg(0));
        out.println(formatter.formatMessage("Импортировано операций: " + count));
        printAlerts(wallet);
    }

    private void requireAuthenticated() {
        if (!authService.isAuthenticated()) {
            throw new IllegalArgumentException("Сначала выполните login");
        }
    }

    private void printAlerts(Wallet wallet) {
        List<String> alerts = walletService.getAlerts(wallet);
        if (!alerts.isEmpty()) {
            out.println(formatter.formatAlerts(alerts));
        }
    }
}