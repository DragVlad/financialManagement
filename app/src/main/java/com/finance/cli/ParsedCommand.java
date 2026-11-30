package com.finance.cli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParsedCommand {

    private final Command command;
    private final List<String> args;

    public ParsedCommand(Command command, List<String> args) {
        this.command = command;
        this.args = Collections.unmodifiableList(new ArrayList<>(args));
    }

    public Command getCommand() {
        return command;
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
            throw new IllegalArgumentException(
                    "Ожидалось аргументов: " + expected + ", получено: " + args.size());
        }
    }

    public void requireNoArgs() {
        if (!args.isEmpty()) {
            throw new IllegalArgumentException("Команда не принимает аргументов, получено: " + args.size());
        }
    }

    public List<String> parseCategoryList(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) {
            throw new IllegalArgumentException("Список категорий не указан");
        }
        for (String part : raw.split(",")) {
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