package com.bank_restmain.request;

import com.bank_restmain.entity.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UserRequest(
        @NotNull Long id,
        @NotBlank String name,
        @NotBlank String email,
        @NotBlank String hashPassword,
        @NotNull LocalDateTime createdAt,
        @NotNull Role role
        ) {
}
