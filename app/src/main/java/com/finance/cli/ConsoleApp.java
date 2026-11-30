package com.finance.cli;

import com.finance.dao.Persistable;
import com.finance.dao.UserDao;
import com.finance.dao.WalletDao;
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
    private final Persistable<UserDao> userDaoPersistable;
    private final Persistable<WalletDao> walletDaoPersistable;
    private final OutputFormatter formatter;
    private final CommandParser parser;
    private final BufferedReader reader;
    private final PrintStream out;

    private boolean running;

    public ConsoleApp(AuthService authService,
                      WalletService walletService,
                      TransferService transferService,
                      ReportService reportService,
                      Persistable<UserDao> userDaoPersistable,
                      Persistable<WalletDao> walletDaoPersistable,
                      OutputFormatter formatter,
                      CommandParser parser,
                      InputStream in,
                      PrintStream out) {
        this.authService = authService;
        this.walletService = walletService;
        this.transferService = transferService;
        this.reportService = reportService;
        this.userDaoPersistable = userDaoPersistable;
        this.walletDaoPersistable = walletDaoPersistable;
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
            } catch (IllegalArgumentException | IllegalStateException e) {
                out.println(formatter.formatError(e.getMessage()));
            }
        }
        saveAll();
    }

    private void saveAll() {
        userDaoPersistable.persistAll();
        walletDaoPersistable.persistAll();
    }

    private void handle(String line) {
        ParsedCommand parsed = parser.parse(line);
        Command command = parsed.getCommand();
        
        switch (command) {
            case HELP:
                out.println(formatter.formatHelp());
                break;
            case REGISTER:
                handleRegister(parsed);
                break;
            case LOGIN:
                handleLogin(parsed);
                break;
            case LOGOUT:
                handleLogout();
                break;
            case ADD_INCOME:
                handleAddIncome(parsed);
                break;
            case ADD_EXPENSE:
                handleAddExpense(parsed);
                break;
            case ADD_CATEGORY:
                handleAddCategory(parsed);
                break;
            case SET_BUDGET:
                handleSetBudget(parsed);
                break;
            case EDIT_BUDGET:
                handleEditBudget(parsed);
                break;
            case DELETE_CATEGORY:
                handleDeleteCategory(parsed);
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
                handleTotalBy(parsed);
                break;
            case BUDGET_STATUS:
                handleBudgetStatus();
                break;
            case TRANSFER:
                handleTransfer(parsed);
                break;
            case EXPORT:
                handleExport(parsed);
                break;
            case IMPORT:
                handleImport(parsed);
                break;
            case EXIT:
                running = false;
                out.println(formatter.formatMessage("До свидания"));
                break;
            case UNKNOWN:
                throw new IllegalArgumentException("Неизвестная команда. Введите help");
            default:
                throw new IllegalArgumentException("Неизвестная команда: " + command.getToken());
        }
    }

    private void handleRegister(ParsedCommand parsed) {
        parsed.requireArgCount(2);
        authService.register(parsed.getArg(0), parsed.getArg(1));
        out.println(formatter.formatMessage("Пользователь зарегистрирован: " + parsed.getArg(0)));
    }

    private void handleLogin(ParsedCommand parsed) {
        parsed.requireArgCount(2);
        authService.login(parsed.getArg(0), parsed.getArg(1));
        out.println(formatter.formatMessage("Вы вошли как " + authService.getCurrentUser().getLogin()));
    }

    private void handleLogout() {
        if (!authService.isAuthenticated()) {
            throw new IllegalArgumentException("Вы не авторизованы");
        }
        authService.logout();
        out.println(formatter.formatMessage("Вы вышли из системы"));
    }

    private void handleAddIncome(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.addIncome(wallet, parsed.getArg(0), parsed.getArg(1), LocalDate.now());
        out.println(formatter.formatMessage("Доход добавлен: " + parsed.getArg(0) + " " + parsed.getArg(1)));
        printAlerts(wallet);
    }

    private void handleAddExpense(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.addExpense(wallet, parsed.getArg(0), parsed.getArg(1), LocalDate.now());
        out.println(formatter.formatMessage("Расход добавлен: " + parsed.getArg(0) + " " + parsed.getArg(1)));
        printAlerts(wallet);
    }

    private void handleAddCategory(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        walletService.addCategory(wallet, parsed.getArg(0));
        out.println(formatter.formatMessage("Категория создана: " + parsed.getArg(0)));
    }

    private void handleSetBudget(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.setBudget(wallet, parsed.getArg(0), parsed.getArg(1));
        out.println(formatter.formatMessage("Бюджет установлен: " + parsed.getArg(0) + " " + parsed.getArg(1)));
    }

    private void handleEditBudget(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(2);
        Wallet wallet = authService.getCurrentWallet();
        walletService.editBudget(wallet, parsed.getArg(0), parsed.getArg(1));
        out.println(formatter.formatMessage("Бюджет изменён: " + parsed.getArg(0) + " " + parsed.getArg(1)));
    }

    private void handleDeleteCategory(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        walletService.deleteCategory(wallet, parsed.getArg(0));
        out.println(formatter.formatMessage("Категория удалена: " + parsed.getArg(0)));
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

    private void handleTotalBy(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        List<String> names = parsed.parseCategoryList(parsed.getArg(0));
        Map<Category, BigDecimal> totals = walletService.getExpenseTotalsByCategories(wallet, names);
        BigDecimal sum = BigDecimal.ZERO;
        for (Map.Entry<Category, BigDecimal> entry : totals.entrySet()) {
            out.println("  " + entry.getKey().getName() + ": " + formatter.formatMoney(entry.getValue()));
            sum = sum.add(entry.getValue());
        }
        out.println("Итого (расходы): " + formatter.formatMoney(sum));
    }

    private void handleBudgetStatus() {
        requireAuthenticated();
        Wallet wallet = authService.getCurrentWallet();
        out.println(formatter.formatBudgetStatus(walletService.getBudgetRemainders(wallet)));
    }

    private void handleTransfer(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(3);
        Wallet wallet = authService.getCurrentWallet();
        transferService.transfer(wallet, parsed.getArg(0), parsed.getArg(1),
                parsed.getArg(2), LocalDate.now());
        out.println(formatter.formatMessage("Перевод выполнен: " + parsed.getArg(1)
                + " -> " + parsed.getArg(0) + " (" + parsed.getArg(2) + ")"));
        printAlerts(wallet);
    }

    private void handleExport(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        reportService.export(wallet, parsed.getArg(0));
        out.println(formatter.formatMessage("Экспорт выполнен: " + parsed.getArg(0)));
    }

    private void handleImport(ParsedCommand parsed) {
        requireAuthenticated();
        parsed.requireArgCount(1);
        Wallet wallet = authService.getCurrentWallet();
        int count = reportService.importFile(wallet, parsed.getArg(0));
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