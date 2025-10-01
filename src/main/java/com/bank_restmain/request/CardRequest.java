package com.bank_restmain.request;

import com.bank_restmain.entity.User;
import com.bank_restmain.entity.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CardRequest(
        @NotNull Long id,
        @NotNull Long userId,
        @NotBlank String userEmail,
        @NotNull BigDecimal amount,
        @NotNull User user,
        @NotNull String fullCardNumber,
        @NotNull LocalDate issueDate,
        @NotNull String expiredDate,
        @NotNull String cvv,
        @NotNull String pinCode,
        @NotNull Status status
) {
}
