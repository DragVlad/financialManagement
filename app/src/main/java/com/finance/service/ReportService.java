package com.finance.service;

import com.finance.dao.FileStorage;
import com.finance.model.Operation;
import com.finance.model.Wallet;

import java.nio.file.Path;
import java.nio.file.Paths;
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
}