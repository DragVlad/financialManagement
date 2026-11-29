package com.finance.service;

import com.finance.model.Wallet;
import com.finance.util.MoneyUtil;

import java.math.BigDecimal;

public class ValidationService {

    public void requireLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
    }

    public void requirePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }
    }

    public void requireCategoryName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
    }

    public void requireKnownCategory(Wallet wallet, String categoryName) {
        if (!wallet.hasCategory(categoryName)) {
            throw new IllegalArgumentException("Неизвестная категория: " + categoryName);
        }
    }

    public BigDecimal requireAmount(String raw) {
        return MoneyUtil.parsePositive(raw);
    }

    public BigDecimal requireLimit(String raw) {
        return MoneyUtil.parsePositive(raw);
    }

    public void requirePositiveTransferAmount(String raw) {
        MoneyUtil.parsePositive(raw);
    }
}