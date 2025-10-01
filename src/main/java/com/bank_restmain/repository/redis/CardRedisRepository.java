package com.bank_restmain.repository.redis;

import com.bank_restmain.dto.CardDto;
import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.mapper.CardMapper;
import com.bank_restmain.request.CardRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class CardRedisRepository extends AbstractRedisRepository<CardDto, Card, CardRequest> {

    private RedisTemplate<String, CardDto> redisTemplate;
    private String prefix = "card:";

    @Autowired
    public CardRedisRepository(RedisTemplate<String, Object> redisTemplate,
                               CardMapper cardMapper) {
        super(redisTemplate, "card:", CardDto.class, cardMapper);
    }

    public void save(CardDto cardDto) {redisTemplate.opsForValue()
            .set(prefix + cardDto.getId(), cardDto); }


    public CardDto findByFullCardNumber(String fullCardNumber) {
        Object obj = redisTemplate.opsForValue().get(prefix + fullCardNumber);
        if (obj instanceof CardDto dto) {
            return dto;
        } else if (obj != null) {
            throw new IllegalStateException();
        }
        return null;
    }

    public List<CardDto> findByUserId(long userId) {
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        List<CardDto> rawValues = redisTemplate.opsForValue().multiGet(keys);
        if (rawValues == null || rawValues.isEmpty()) {
            return List.of();
        }

        return rawValues.stream()
                .filter(obj -> obj instanceof CardDto)
                .map(obj -> (CardDto) obj)
                .filter(dto -> dto.getUser() != null &&
                        dto.getUser().getId() != null &&
                        dto.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<CardDto> findByUserEmail(String userEmail) {
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        List<CardDto> rawValues = redisTemplate.opsForValue().multiGet(keys);
        if (rawValues == null || rawValues.isEmpty()) {
            return List.of();
        }

        return rawValues.stream()
                .filter(obj -> obj instanceof CardDto)
                .map(obj -> (CardDto) obj)
                .filter(dto -> dto.getUser() != null &&
                        dto.getUser().getEmail() != null &&
                        dto.getUser().getEmail().equals(userEmail))
                .collect(Collectors.toList());
    }

    public void deleteCardByUserId(long userId) { redisTemplate.delete(prefix + userId); }
    public void deleteCardByUserEmail(String userEmail) { redisTemplate.delete(prefix + userEmail); }
}
