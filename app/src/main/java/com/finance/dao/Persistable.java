package com.finance.dao;


public interface Persistable<T> {
    void persistAll();
}