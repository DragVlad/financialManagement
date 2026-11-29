package com.finance.cli;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {

    private final List<String> args;

    public CommandParser() {
        this.args = new ArrayList<>();
    }

    public Command parse(String line) {
        args.clear();
        if (line == null) {
            return Command.UNKNOWN;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return Command.UNKNOWN;
        }
        String[] parts = trimmed.split("\\s+");
        Command command = Command.fromToken(parts[0]);
        for (int i = 1; i < parts.length; i++) {
            args.add(parts[i]);
        }
        return command;
    }

    public List<String> getArgs() {
        return args;
    }

    public String getArg(int index) {
        if (index < 0 || index >= args.size()) {
            throw new IllegalArgumentException("Недостаточно аргументов команды");
        }
        return args.get(index);
    }

    public int getArgCount() {
        return args.size();
    }

    public void requireArgCount(int expected) {
        if (args.size() != expected) {
            throw new IllegalArgumentException("Ожидалось аргументов: " + expected + ", получено: " + args.size());
        }
    }

    public List<String> parseCategoryList(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) {
            throw new IllegalArgumentException("Список категорий не указан");
        }
        String[] parts = raw.split(",");
        for (String part : parts) {
            String name = part.trim();
            if (!name.isEmpty()) {
                result.add(name);
            }
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Список категорий пуст");
        }
        return result;
    }
}