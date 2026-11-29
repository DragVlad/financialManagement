package com.finance.cli;

import com.finance.service.AuthService;
import com.finance.service.ReportService;
import com.finance.service.TransferService;
import com.finance.service.WalletService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class ConsoleApp {

    private final AuthService authService;
    private final WalletService walletService;
    private final TransferService transferService;
    private final ReportService reportService;
    private final OutputFormatter formatter;
    private final CommandParser parser;
    private final BufferedReader reader;
    private final PrintStream out;

    private boolean running;

    public ConsoleApp(AuthService authService,
                      WalletService walletService,
                      TransferService transferService,
                      ReportService reportService,
                      OutputFormatter formatter,
                      CommandParser parser,
                      InputStream in,
                      PrintStream out) {
        this.authService = authService;
        this.walletService = walletService;
        this.transferService = transferService;
        this.reportService = reportService;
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
}