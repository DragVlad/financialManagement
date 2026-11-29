package com.finance.cli;

import com.finance.model.Budget;
import com.finance.model.Category;
import com.finance.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class OutputFormatter {

    public String formatMoney(BigDecimal value) {
        return MoneyUtil.format(value);
    }

    public String formatIncomeTotal(BigDecimal total) {
        return "Общий доход: " + formatMoney(total);
    }

    public String formatExpenseTotal(BigDecimal total) {
        return "Общие расходы: " + formatMoney(total);
    }

    public String formatBalance(BigDecimal balance) {
        return "Баланс: " + formatMoney(balance);
    }

    public String formatCategoryTotals(String title, Map<Category, BigDecimal> totals) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(System.lineSeparator());
        if (totals.isEmpty()) {
            sb.append("  (нет данных)");
            return sb.toString();
        }
        for (Map.Entry<Category, BigDecimal> entry : totals.entrySet()) {
            sb.append("  ")
                    .append(entry.getKey().getName())
                    .append(": ")
                    .append(formatMoney(entry.getValue()))
                    .append(System.lineSeparator());
        }
        return sb.toString().trim();
    }

    public String formatBudgetStatus(Map<Budget, BigDecimal> statuses) {
        StringBuilder sb = new StringBuilder();
        sb.append("Бюджет по категориям:");
        if (statuses.isEmpty()) {
            sb.append(System.lineSeparator()).append("  (нет бюджетов)");
            return sb.toString();
        }
        for (Map.Entry<Budget, BigDecimal> entry : statuses.entrySet()) {
            Budget budget = entry.getKey();
            BigDecimal spent = budget.getLimit().subtract(entry.getValue());
            sb.append(System.lineSeparator())
                    .append("  ")
                    .append(budget.getCategory().getName())
                    .append(": лимит ").append(formatMoney(budget.getLimit()))
                    .append(", потрачено ").append(formatMoney(spent))
                    .append(", остаток ").append(formatMoney(entry.getValue()));
        }
        return sb.toString();
    }

    public String formatAlerts(List<String> alerts) {
        StringBuilder sb = new StringBuilder();
        for (String alert : alerts) {
            sb.append("! ").append(alert).append(System.lineSeparator());
        }
        return sb.toString().trim();
    }

    public String formatMessage(String message) {
        return message;
    }

    public String formatError(String message) {
        return "Ошибка: " + message;
    }

    public String formatHelp() {
        StringBuilder sb = new StringBuilder();
        sb.append("Доступные команды:").append(System.lineSeparator());
        sb.append("  help                                         - список команд").append(System.lineSeparator());
        sb.append("  register <login> <password>                  - регистрация").append(System.lineSeparator());
        sb.append("  login <login> <password>                     - вход").append(System.lineSeparator());
        sb.append("  logout                                       - выход").append(System.lineSeparator());
        sb.append("  add-income <category> <amount>               - добавить доход").append(System.lineSeparator());
        sb.append("  add-expense <category> <amount>              - добавить расход").append(System.lineSeparator());
        sb.append("  add-category <name>                          - создать категорию").append(System.lineSeparator());
        sb.append("  set-budget <category> <limit>                - установить бюджет").append(System.lineSeparator());
        sb.append("  edit-budget <category> <limit>               - изменить бюджет").append(System.lineSeparator());
        sb.append("  delete-category <name>                       - удалить категорию").append(System.lineSeparator());
        sb.append("  budgets                                      - список бюджетов").append(System.lineSeparator());
        sb.append("  summary                                      - сводка").append(System.lineSeparator());
        sb.append("  category-totals                              - итоги по категориям").append(System.lineSeparator());
        sb.append("  total-by <cat1,cat2,...>                     - сумма по категориям").append(System.lineSeparator());
        sb.append("  budget-status                                - статус бюджетов").append(System.lineSeparator());
        sb.append("  transfer <login> <amount> <category>         - перевод").append(System.lineSeparator());
        sb.append("  export <path.csv>                            - экспорт отчёта").append(System.lineSeparator());
        sb.append("  import <path.csv>                            - импорт отчёта").append(System.lineSeparator());
        sb.append("  exit                                         - выход с сохранением");
        return sb.toString();
    }
}