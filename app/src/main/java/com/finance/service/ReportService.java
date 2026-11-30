package com.finance.service;

import com.finance.dao.FileStorage;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Operation;
import com.finance.model.Wallet;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private static final String HEADER = "type,date,category,amount";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private final FileStorage fileStorage;

    public ReportService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    public void export(Wallet wallet, String pathRaw) {
        if (pathRaw == null || pathRaw.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь для экспорта не указан");
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Operation operation : wallet.getOperations()) {
            lines.add(operation.getType() + ","
                    + operation.getDate().format(DATE) + ","
                    + operation.getCategory().getName() + ","
                    + operation.getAmount().toPlainString());
        }
        Path path = Paths.get(pathRaw.trim());
        fileStorage.writeLines(path, lines);
    }

    public int importFile(Wallet wallet, String pathRaw) {
        if (pathRaw == null || pathRaw.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь для импорта не указан");
        }
        Path path = Paths.get(pathRaw.trim());
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Файл не найден: " + pathRaw);
        }
        List<String> lines = fileStorage.readLines(path);
        List<Operation> parsed = new ArrayList<>();
        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.trim().isEmpty()) {
                continue;
            }
            if (lineNumber == 1 && line.startsWith(HEADER)) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 4) {
                throw new IllegalArgumentException("Строка " + lineNumber + ": некорректный CSV: " + line);
            }
            String type = parts[0].trim();
            LocalDate date;
            try {
                date = LocalDate.parse(parts[1].trim(), DATE);
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("Строка " + lineNumber + ": некорректная дата: " + parts[1]);
            }
            String categoryName = parts[2].trim();
            if (categoryName.isEmpty()) {
                throw new IllegalArgumentException("Строка " + lineNumber + ": пустая категория");
            }
            BigDecimal amount;
            try {
                amount = new BigDecimal(parts[3].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Строка " + lineNumber + ": некорректная сумма: " + parts[3]);
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Строка " + lineNumber + ": сумма должна быть > 0: " + parts[3]);
            }
            Category category = wallet.findCategory(categoryName);
            if (category == null) {
                category = new Category(categoryName);
                wallet.addCategory(category);
            }
            Operation op;
            if (Income.TYPE.equals(type)) {
                op = new Income(category, amount, date);
            } else if (Expense.TYPE.equals(type)) {
                op = new Expense(category, amount, date);
            } else {
                throw new IllegalArgumentException("Строка " + lineNumber + ": неизвестный тип: " + type);
            }
            parsed.add(op);
        }
        int imported = 0;
        for (Operation op : parsed) {
            wallet.addOperation(op);
            imported++;
        }
        return imported;
    }
}