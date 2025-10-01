package com.bank_restmain.service;

import com.bank_restmain.mapper.MapperContract;
import com.bank_restmain.repository.redis.RedisRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractServiceTest {
	@Mock
	private JpaRepository<TestEntity, Long> jpa;
	@Mock
	private RedisRepository<TestEntity, TestDto> redis;
	@Mock
	private MapperContract<TestDto, TestEntity, TestRequest> mapper;

	private TestService service;

	@BeforeEach
	void setUp() {
		service = new TestService(jpa, redis, mapper);
	}

	@Test
	void save_persistsAndInvalidatesCache() throws Exception {
		TestEntity saved = new TestEntity(1L);
		when(mapper.fromRequest(any())).thenReturn(new TestEntity(null));
		when(jpa.save(any(TestEntity.class))).thenReturn(saved);

		service.save(new TestRequest());

		verify(redis).deleteById(1L);
	}

	@Test
	void findAll_mapsEntitiesToDtos() {
		when(jpa.findAll()).thenReturn(List.of(new TestEntity(1L), new TestEntity(2L)));
		when(mapper.toDto(any())).thenReturn(new TestDto());
		List<TestDto> result = service.findAll();
		assertEquals(2, result.size());
	}

	@Test
	void findById_usesCache_thenDb_andCaches() throws Exception {
		when(redis.getById(5L)).thenReturn(null);
		when(jpa.findById(5L)).thenReturn(Optional.of(new TestEntity(5L)));
		when(mapper.toDto(any())).thenReturn(new TestDto());

		TestDto dto = service.findById(5L);
		assertNotNull(dto);
		verify(redis).save(any(TestEntity.class), eq(5L));
	}

	@Test
	void deleteById_checksExistence_thenDeletes() {
		when(jpa.existsById(9L)).thenReturn(true);
		service.deleteById(9L);
		verify(jpa).deleteById(9L);
		verify(redis).deleteById(9L);
	}

	// Minimal types for testing
	private static class TestEntity {
		private Long id;
		TestEntity(Long id) { this.id = id; }
		public Long getId() { return id; }
	}
	private static class TestDto {}
	private static class TestRequest {}

	private static class TestService extends AbstractService<TestDto, TestEntity, TestRequest> {
		TestService(JpaRepository<TestEntity, Long> jpa, RedisRepository<TestEntity, TestDto> redis, MapperContract<TestDto, TestEntity, TestRequest> mapper) {
			super(jpa, redis, TestEntity.class, mapper);
		}
	}
} 