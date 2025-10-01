package com.bank_restmain.dto;

import com.bank_restmain.entity.enums.Role;
import java.time.LocalDateTime;
import java.util.Collection;

public record UserDto(Long id,
                      String name,
                      String email,
                      String hashPassword,
                      LocalDateTime createdAt,
                      Role role) {
    public Long getId() { return id; }

    public Collection<Object> getAuthorities() {return UserDto.this.getAuthorities();}
}
