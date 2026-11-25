package com.finance.dao;

import com.finance.model.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserDaoImpl implements UserDao {

    private final FileStorage fileStorage;
    private final Map<String, User> users;

    public UserDaoImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.users = new LinkedHashMap<>();
    }

    @Override
    public User findByLogin(String login) {
        return users.get(login);
    }

    @Override
    public void save(User user) {
        users.put(user.getLogin(), user);
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }
}