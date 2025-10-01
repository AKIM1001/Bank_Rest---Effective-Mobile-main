package com.bank_restmain.mapper;

import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.User;
import com.bank_restmain.request.UserRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper extends MapperContract<UserDto, User, UserRequest> {
    UserDto entityToDto(User user);
    User requestToEntity(UserRequest userRequest);
}
