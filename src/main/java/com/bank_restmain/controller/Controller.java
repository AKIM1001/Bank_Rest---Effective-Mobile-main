package com.bank_restmain.controller;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public interface Controller<D, T, R> {
    void save(R r) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    List<D> findAll();

    D findById(long id) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    void deleteById(long id);
}

