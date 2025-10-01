package com.bank_restmain.service;

import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.User;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.mapper.UserMapper;
import com.bank_restmain.repository.jpa.UserJpaRepository;
import com.bank_restmain.repository.redis.UserRedisRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
	@Mock
	private UserJpaRepository userJpaRepository;
	@Mock
	private UserRedisRepository userRedisRepository;
	@Mock
	private UserMapper userMapper;

	@InjectMocks
	private UserService userService;

	@Test
	void findByEmail_returnsCached_whenPresentInRedis() {
		UserDto cached = new UserDto(1L, "John", "john@example.com", "hash", LocalDateTime.now(), null);
		when(userRedisRepository.findByEmail("john@example.com")).thenReturn(cached);

		UserDto result = userService.findByEmail("john@example.com");

		assertSame(cached, result);
		verify(userJpaRepository, never()).findByEmail(anyString());
		verify(userRedisRepository, never()).save(any());
	}

	@Test
	void findByEmail_loadsFromDbAndCaches_whenNotInRedis() {
		when(userRedisRepository.findByEmail("mary@example.com")).thenReturn(null);

		User user = new User();
		user.setId(42L);
		user.setEmail("mary@example.com");
		when(userJpaRepository.findByEmail("mary@example.com")).thenReturn(Optional.of(user));

		UserDto mapped = new UserDto(42L, "Mary", "mary@example.com", "hash", LocalDateTime.now(), null);
		when(userMapper.toDto(user)).thenReturn(mapped);

		UserDto result = userService.findByEmail("mary@example.com");

		assertEquals(mapped, result);
		verify(userRedisRepository).save(mapped);
	}

	@Test
	void deleteByEmail_throws_whenNotExists() {
		when(userJpaRepository.existsByEmail("absent@example.com")).thenReturn(false);
		assertThrows(EntityNotFoundException.class, () -> userService.deleteByEmail("absent@example.com"));
		verify(userRedisRepository, never()).deleteByEmail(anyString());
	}

	@Test
	void deleteByEmail_deletesTwice_whenExists() {
		when(userJpaRepository.existsByEmail("john@example.com")).thenReturn(true);

		userService.deleteByEmail("john@example.com");

		verify(userRedisRepository, times(2)).deleteByEmail("john@example.com");
	}
} 