package com.bank_restmain.dto;

import com.bank_restmain.entity.User;
import com.bank_restmain.entity.enums.Status;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardDto(Long id,
                      Long userId,
                      String userEmail,
                      BigDecimal amount,
                      User user,
                      String fullCardNumber,
                      LocalDate issueDate,
                      String expiredDate,
                      String cvv,
                      String pinCode,
                      Status status) {
    public Long getId() {return user.getId();}
    public User getUser() {return user;}
}
