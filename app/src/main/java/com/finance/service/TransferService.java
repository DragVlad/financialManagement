package com.finance.service;

import com.finance.dao.UserDao;
import com.finance.dao.WalletDao;
import com.finance.model.Category;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.User;
import com.finance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransferService {

    private final UserDao userDao;
    private final WalletDao walletDao;
    private final ValidationService validationService;

    public TransferService(UserDao userDao, WalletDao walletDao, ValidationService validationService) {
        this.userDao = userDao;
        this.walletDao = walletDao;
        this.validationService = validationService;
    }

    public void transfer(Wallet senderWallet, String recipientLogin, String amountRaw,
                         String categoryName, LocalDate date) {
        validationService.requireLogin(recipientLogin);
        BigDecimal amount = validationService.requireAmount(amountRaw);
        validationService.requireKnownCategory(senderWallet, categoryName);

        User recipient = userDao.findByLogin(recipientLogin);
        if (recipient == null) {
            throw new IllegalArgumentException("Получатель не найден: " + recipientLogin);
        }
        if (recipientLogin.equals(senderWallet.getLogin())) {
            throw new IllegalArgumentException("Нельзя переводить самому себе");
        }
        Wallet recipientWallet = walletDao.findByLogin(recipientLogin);
        if (recipientWallet == null) {
            recipientWallet = new Wallet(recipientLogin);
            walletDao.save(recipientWallet);
        }
        if (!recipientWallet.hasCategory(categoryName)) {
            recipientWallet.addCategory(new Category(categoryName));
        }

        Category senderCategory = senderWallet.findCategory(categoryName);
        Category recipientCategory = recipientWallet.findCategory(categoryName);

        senderWallet.addOperation(new Expense(senderCategory, amount, date));
        recipientWallet.addOperation(new Income(recipientCategory, amount, date));
    }
}