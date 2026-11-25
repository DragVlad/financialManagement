package com.finance.dao;

import com.finance.model.Wallet;

public interface WalletDao {

    Wallet findByLogin(String login);

    void save(Wallet wallet);

    void delete(String login);
}