package com.bank_restmain.request;

import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.User;
import com.bank_restmain.entity.enums.Type;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionRequest(@NotNull Long id,
                                 @NotNull Long cardId,
                                 @NotNull Long userId,
                                 @NotNull User user,
                                 @NotNull BigDecimal amount,
                                 @NotNull Card card,
                                 @NotNull Type type,
                                 @NotNull LocalDateTime timeStamp) {
    public String getPinCode() {return card.getPinCode();}
    public BigDecimal getAmount() {return amount;}
}
