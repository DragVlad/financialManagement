package com.finance.dao;

import com.finance.model.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserDaoImpl implements UserDao, Persistable<UserDao> {

    private static final String SEP = ",";

    private final FileStorage fileStorage;
    private final Map<String, User> users;

    public UserDaoImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.users = new LinkedHashMap<>();
        loadAll();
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
        return new ArrayList<>(users.values());
    }

    @Override
    public void persistAll() {
        List<String> lines = new ArrayList<>();
        for (User user : users.values()) {
            lines.add(user.getLogin() + SEP + user.getPasswordHash());
        }
        fileStorage.writeLines(fileStorage.getUsersFile(), lines);
    }

    private void loadAll() {
        List<String> lines = fileStorage.readLines(fileStorage.getUsersFile());
        for (String line : lines) {
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(SEP, -1);
            if (parts.length < 2) {
                continue;
            }
            users.put(parts[0], new User(parts[0], parts[1]));
        }
    }
}