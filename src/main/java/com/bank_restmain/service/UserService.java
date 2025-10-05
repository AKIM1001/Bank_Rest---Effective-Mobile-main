package com.bank_restmain.service;

import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.User;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.mapper.UserMapper;
import com.bank_restmain.repository.jpa.UserJpaRepository;
import com.bank_restmain.repository.redis.UserRedisRepository;
import com.bank_restmain.request.UserRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService extends AbstractService<UserDto, User, UserRequest> {

    private UserJpaRepository userJpaRepository;
    private UserRedisRepository userRedisRepository;
    private UserMapper userMapper;

    /**
     * Сервис для работы с пользователями.
     * Расширяет {@link AbstractService} и предоставляет методы для:
     * поиска пользователя по email и удаления пользователя по email.
     */

    @Autowired
    public UserService(UserJpaRepository userJpaRepository,
                       UserRedisRepository userRedisRepository,
                       UserMapper userMapper) {
        super(userJpaRepository, userRedisRepository, User.class, userMapper);
    }

    public UserDto findByEmail(String email) throws EntityNotFoundException {
        UserDto cachedUser = userRedisRepository.findByEmail(email);
        if (cachedUser != null) {
            return cachedUser;
        }
        User user = userJpaRepository.findByEmail(email).orElseThrow(EntityNotFoundException::new);
        UserDto userDto = userMapper.toDto(user);
        userRedisRepository.save(userDto);
        return userDto;
    }

    public void deleteByEmail(String email) throws EntityNotFoundException {
        if (!userJpaRepository.existsByEmail(email)) {
            throw new EntityNotFoundException();
        }
        userRedisRepository.deleteByEmail(email);
        userRedisRepository.deleteByEmail(email);
    }
}
