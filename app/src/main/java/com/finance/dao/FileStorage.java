package com.finance.dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {

    private final Path usersFile;
    private final Path walletsDir;

    public FileStorage(String dataDir) {
        Path base = Paths.get(dataDir);
        this.usersFile = base.resolve("users.csv");
        this.walletsDir = base.resolve("wallets");
    }

    public FileStorage(Path usersFile, Path walletsDir) {
        this.usersFile = usersFile;
        this.walletsDir = walletsDir;
    }

    public Path getUsersFile() {
        return usersFile;
    }

    public Path getWalletsDir() {
        return walletsDir;
    }

    public Path getWalletFile(String login) {
        return walletsDir.resolve(login + ".csv");
    }

    public List<String> readLines(Path file) {
        List<String> lines = new ArrayList<>();
        if (!Files.exists(file)) {
            return lines;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + file, e);
        }
        return lines;
    }

    public void writeLines(Path file, List<String> lines) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи файла: " + file, e);
        }
    }

    public void ensureDirectories() {
        try {
            Path parent = usersFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.createDirectories(walletsDir);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка создания директорий", e);
        }
    }
}