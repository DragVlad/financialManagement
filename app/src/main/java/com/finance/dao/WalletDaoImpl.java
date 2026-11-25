package com.finance.dao;

import com.finance.model.Wallet;

import java.util.LinkedHashMap;
import java.util.Map;

public class WalletDaoImpl implements WalletDao {

    private final FileStorage fileStorage;
    private final Map<String, Wallet> wallets;

    public WalletDaoImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.wallets = new LinkedHashMap<>();
    }

    @Override
    public Wallet findByLogin(String login) {
        return wallets.get(login);
    }

    @Override
    public void save(Wallet wallet) {
        wallets.put(wallet.getLogin(), wallet);
    }

    @Override
    public void delete(String login) {
        wallets.remove(login);
    }
}