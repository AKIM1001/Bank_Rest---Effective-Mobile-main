package com.bank_restmain.repository.redis;

import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.User;
import com.bank_restmain.mapper.UserMapper;
import com.bank_restmain.request.UserRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRedisRepository extends AbstractRedisRepository<UserDto, User, UserRequest> {

    private RedisTemplate<String, UserDto> redisTemplate;
    private String prefix = "user:";

    @Autowired
    public UserRedisRepository(RedisTemplate<String, Object> redisTemplate,
                               UserMapper userMapper) {
        super(redisTemplate, "user:", UserDto.class, userMapper);
    }

    public void save(UserDto userDto) {redisTemplate.opsForValue()
            .set(prefix + userDto.getId(), userDto); }

    public UserDto findByEmail(String email) {
        Object obj = redisTemplate.opsForValue().get(prefix + email);
        if (obj instanceof UserDto dto) {
            return dto;
        } else if (obj != null) {
            throw new IllegalStateException();
        }
        return null;
    }

    public void deleteByEmail(String email) { redisTemplate.delete(prefix + email); }
}
