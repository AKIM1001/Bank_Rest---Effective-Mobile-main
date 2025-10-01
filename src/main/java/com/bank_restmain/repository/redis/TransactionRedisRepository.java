package com.bank_restmain.repository.redis;

import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.mapper.MapperContract;
import com.bank_restmain.mapper.TransactionMapper;
import com.bank_restmain.mapper.UserMapper;
import com.bank_restmain.request.TransactionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class TransactionRedisRepository extends AbstractRedisRepository<TransactionDto, Transaction, TransactionRequest> {

    private RedisTemplate<String, TransactionDto> redisTemplate;
    private String prefix = "transaction:";

    @Autowired
    public TransactionRedisRepository(RedisTemplate<String, Object> redisTemplate,
                               TransactionMapper transactionMapper) {
        super(redisTemplate, "transaction:", TransactionDto.class, transactionMapper);
    }

    public void save(TransactionDto transactionDto) {redisTemplate.opsForValue()
            .set(prefix + transactionDto.getId(), transactionDto); }

    public List<TransactionDto> findByUserId(long userId) {
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        List<TransactionDto> rawValues = redisTemplate.opsForValue().multiGet(keys);
        if (rawValues == null || rawValues.isEmpty()) {
            return List.of();
        }

        return rawValues.stream()
                .filter(obj -> obj instanceof TransactionDto)
                .map(obj -> (TransactionDto) obj)
                .filter(dto -> dto.getUser() != null &&
                        dto.getUser().getId() != null &&
                        dto.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<TransactionDto> findByUserEmail(String userEmail) {
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        List<TransactionDto> rawValues = redisTemplate.opsForValue().multiGet(keys);
        if (rawValues == null || rawValues.isEmpty()) {
            return List.of();
        }

        return rawValues.stream()
                .filter(obj -> obj instanceof TransactionDto)
                .map(obj -> (TransactionDto) obj)
                .filter(dto -> dto.getUser() != null &&
                        dto.getUser().getEmail() != null &&
                        dto.getUser().getEmail().equals(userEmail))
                .collect(Collectors.toList());
    }

    public void deleteTransactionByUserId(long userId) { redisTemplate.delete(prefix + userId); }
}
