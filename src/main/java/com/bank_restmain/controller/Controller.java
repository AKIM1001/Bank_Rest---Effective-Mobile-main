package com.bank_restmain.controller;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
/**
 * Общий интерфейс CRUD-контроллера для работы с сущностями.
 *
         * @param <D> тип DTO
 * @param <T> тип сущности
 * @param <R> тип объекта запроса
 */
public interface Controller<D, T, R> {
    void save(R r) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    List<D> findAll();

    D findById(long id) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    void deleteById(long id);
}

