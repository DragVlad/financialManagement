package com.finance.dao;

import com.finance.model.Budget;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Operation;
import com.finance.model.Wallet;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WalletDaoImpl implements WalletDao, Persistable<WalletDao> {

    private static final String OP_PREFIX = "#OP";
    private static final String BUDGET_PREFIX = "#BUDGET";
    private static final String CATEGORY_PREFIX = "#CATEGORY";
    private static final String SEP = ",";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private final FileStorage fileStorage;
    private final Map<String, Wallet> wallets;

    public WalletDaoImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.wallets = new LinkedHashMap<>();
    }

    @Override
    public Wallet findByLogin(String login) {
        Wallet wallet = wallets.get(login);
        if (wallet != null) {
            return wallet;
        }
        Path file = fileStorage.getWalletFile(login);
        if (!Files.exists(file)) {
            return null;
        }
        wallet = load(login, file);
        wallets.put(login, wallet);
        return wallet;
    }

    @Override
    public void save(Wallet wallet) {
        wallets.put(wallet.getLogin(), wallet);
    }

    @Override
    public void delete(String login) {
        wallets.remove(login);
    }

    @Override
    public void persistAll() {
        for (Wallet wallet : wallets.values()) {
            persist(wallet);
        }
    }

    public void persist(Wallet wallet) {
        List<String> lines = new ArrayList<>();
        for (Category category : wallet.getCategories()) {
            lines.add(CATEGORY_PREFIX + SEP + category.getName());
        }
        for (Budget budget : wallet.getBudgets().values()) {
            lines.add(BUDGET_PREFIX + SEP + budget.getCategory().getName() + SEP
                    + budget.getLimit().toPlainString());
        }
        for (Operation operation : wallet.getOperations()) {
            lines.add(OP_PREFIX + SEP + operation.getType() + SEP
                    + operation.getDate().format(DATE) + SEP
                    + operation.getCategory().getName() + SEP
                    + operation.getAmount().toPlainString());
        }
        fileStorage.writeLines(fileStorage.getWalletFile(wallet.getLogin()), lines);
    }

    private Wallet load(String login, Path file) {
        Wallet wallet = new Wallet(login);
        List<String> lines = fileStorage.readLines(file);
        for (String line : lines) {
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(SEP, -1);
            if (parts.length == 0) {
                continue;
            }
            String prefix = parts[0];
            if (CATEGORY_PREFIX.equals(prefix) && parts.length == 2) {
                wallet.addCategory(new Category(parts[1]));
            } else if (BUDGET_PREFIX.equals(prefix) && parts.length == 3) {
                Category category = wallet.findCategory(parts[1]);
                if (category == null) {
                    category = new Category(parts[1]);
                    wallet.addCategory(category);
                }
                wallet.setBudget(new Budget(category, new BigDecimal(parts[2])));
            } else if (OP_PREFIX.equals(prefix) && parts.length == 5) {
                Category category = wallet.findCategory(parts[3]);
                if (category == null) {
                    category = new Category(parts[3]);
                    wallet.addCategory(category);
                }
                String type = parts[1];
                LocalDate date = LocalDate.parse(parts[2], DATE);
                BigDecimal amount = new BigDecimal(parts[4]);
                if (Income.TYPE.equals(type)) {
                    wallet.addOperation(new Income(category, amount, date));
                } else if (Expense.TYPE.equals(type)) {
                    wallet.addOperation(new Expense(category, amount, date));
                }
            }
        }
        return wallet;
    }
}