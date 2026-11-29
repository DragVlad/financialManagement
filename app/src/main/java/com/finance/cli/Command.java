package com.finance.cli;

public enum Command {
    HELP("help"),
    REGISTER("register"),
    LOGIN("login"),
    LOGOUT("logout"),
    ADD_INCOME("add-income"),
    ADD_EXPENSE("add-expense"),
    ADD_CATEGORY("add-category"),
    SET_BUDGET("set-budget"),
    EDIT_BUDGET("edit-budget"),
    DELETE_CATEGORY("delete-category"),
    BUDGETS("budgets"),
    SUMMARY("summary"),
    CATEGORY_TOTALS("category-totals"),
    TOTAL_BY("total-by"),
    BUDGET_STATUS("budget-status"),
    TRANSFER("transfer"),
    EXPORT("export"),
    IMPORT("import"),
    EXIT("exit"),
    UNKNOWN("");

    private final String token;

    Command(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public static Command fromToken(String token) {
        for (Command command : values()) {
            if (command.token.equals(token)) {
                return command;
            }
        }
        return UNKNOWN;
    }
}