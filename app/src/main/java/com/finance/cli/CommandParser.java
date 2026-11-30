package com.finance.cli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandParser {

    public ParsedCommand parse(String line) {
        if (line == null) {
            return new ParsedCommand(Command.UNKNOWN, Collections.emptyList());
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return new ParsedCommand(Command.UNKNOWN, Collections.emptyList());
        }
        String[] parts = trimmed.split("\\s+");
        Command command = Command.fromToken(parts[0]);
        List<String> args = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            args.add(parts[i]);
        }
        return new ParsedCommand(command, args);
    }
}