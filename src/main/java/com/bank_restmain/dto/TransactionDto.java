package com.bank_restmain.dto;

import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.User;
import com.bank_restmain.entity.enums.Type;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDto(Long id,
                             Long cardId,
                             Long userId,
                             User user,
                             BigDecimal amount,
                             Card card,
                             Type type,
                             LocalDateTime timeStamp) {

    public User getUser() {return user;}
    public long getId() {return user.getId();}
}
