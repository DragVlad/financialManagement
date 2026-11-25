package com.finance.dao;

import com.finance.model.User;

import java.util.List;

public interface UserDao {

    User findByLogin(String login);

    void save(User user);

    List<User> findAll();
}