package com.finance.service;

import com.finance.dao.UserDao;
import com.finance.dao.WalletDao;
import com.finance.model.User;
import com.finance.model.Wallet;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {

    private final UserDao userDao;
    private final WalletDao walletDao;
    private final ValidationService validationService;
    private User currentUser;

    public AuthService(UserDao userDao, WalletDao walletDao, ValidationService validationService) {
        this.userDao = userDao;
        this.walletDao = walletDao;
        this.validationService = validationService;
        this.currentUser = null;
    }

    public void register(String login, String password) {
        validationService.requireLogin(login);
        validationService.requirePassword(password);
        if (userDao.findByLogin(login) != null) {
            throw new IllegalArgumentException("Пользователь уже существует: " + login);
        }
        User user = new User(login, hash(password));
        userDao.save(user);
        walletDao.save(new Wallet(login));
    }

    public boolean login(String login, String password) {
        validationService.requireLogin(login);
        validationService.requirePassword(password);
        User user = userDao.findByLogin(login);
        if (user == null) {
            throw new IllegalArgumentException("Пользователь не найден: " + login);
        }
        if (!user.getPasswordHash().equals(hash(password))) {
            throw new IllegalArgumentException("Неверный пароль");
        }
        Wallet wallet = walletDao.findByLogin(login);
        if (wallet == null) {
            wallet = new Wallet(login);
            walletDao.save(wallet);
        }
        currentUser = user;
        return true;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public Wallet getCurrentWallet() {
        if (currentUser == null) {
            return null;
        }
        return walletDao.findByLogin(currentUser.getLogin());
    }

    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 недоступен", e);
        }
    }
}