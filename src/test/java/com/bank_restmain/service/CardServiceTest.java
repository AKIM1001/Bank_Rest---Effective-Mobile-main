package com.bank_restmain.service;

import com.bank_restmain.dto.CardDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.enums.Status;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.mapper.CardMapper;
import com.bank_restmain.repository.jpa.CardJpaRepository;
import com.bank_restmain.repository.redis.CardRedisRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {
	@Mock
	private CardJpaRepository cardJpaRepository;
	@Mock
	private CardRedisRepository cardRedisRepository;
	@Mock
	private CardMapper cardMapper;

	@InjectMocks
	private CardService cardService;

	@Test
	void findByUserId_returnsCached_whenPresent() {
		List<CardDto> cached = List.of(new CardDto(1L, 10L, "u@e", BigDecimal.TEN, null, "1111222233334444", LocalDate.now(), "", "123", "0000", Status.ACTIVE));
		when(cardRedisRepository.findByUserId(10L)).thenReturn(cached);
		List<CardDto> result = cardService.findByUserId(10L);
		assertSame(cached, result);
		verify(cardJpaRepository, never()).findByUserId(anyLong());
	}

	@Test
	void findByUserId_loadsFromDbAndCaches_whenNotInRedis() {
		when(cardRedisRepository.findByUserId(20L)).thenReturn(null);
		Card entity = new Card();
		entity.setId(1L);
		when(cardJpaRepository.findByUserId(20L)).thenReturn(List.of(entity));
		CardDto dto = new CardDto(1L, 20L, "u@e", BigDecimal.ONE, null, "1111222233334444", LocalDate.now(), "", "123", "0000", Status.ACTIVE);
		when(cardMapper.toDto(entity)).thenReturn(dto);

		List<CardDto> result = cardService.findByUserId(20L);
		assertEquals(1, result.size());
		verify(cardRedisRepository).save(dto);
	}

	@Test
	void findByFullCardNumber_usesCache_thenDb() {
		CardDto cached = new CardDto(5L, 10L, "e", BigDecimal.TEN, null, "4444", LocalDate.now(), "", "123", "0000", Status.ACTIVE);
		when(cardRedisRepository.findByFullCardNumber("4444")).thenReturn(cached);
		assertSame(cached, cardService.findByFullCardNumber("4444"));

		when(cardRedisRepository.findByFullCardNumber("5555")).thenReturn(null);
		Card card = new Card(); card.setId(9L);
		when(cardJpaRepository.findByFullCardNumber("5555")).thenReturn(Optional.of(card));
		CardDto dto = new CardDto(9L, 10L, "e", BigDecimal.ONE, null, "5555", LocalDate.now(), "", "123", "0000", Status.ACTIVE);
		when(cardMapper.entityToDto(card)).thenReturn(dto);
		CardDto out = cardService.findByFullCardNumber("5555");
		assertEquals(dto, out);
		verify(cardRedisRepository).save(dto);
	}

	@Test
	void deleteCardByUserId_checksExistence_thenDeletes() {
		when(cardJpaRepository.existsByUserId(33L)).thenReturn(true);
		cardService.deleteCardByUserId(33L);
		verify(cardRedisRepository).deleteById(33L);
		verify(cardJpaRepository).deleteById(33L);
	}

	@Test
	void deleteCardByUserId_throws_whenMissing() {
		when(cardJpaRepository.existsByUserId(33L)).thenReturn(false);
		assertThrows(EntityNotFoundException.class, () -> cardService.deleteCardByUserId(33L));
	}

	@Test
	void toggleCardStatus_flipsBetweenActiveAndBlocked() {
		Card card = new Card();
		card.setId(1L);
		card.setFullCardNumber("1111222233334444");
		card.setPinCode("0000");
		card.setIssueDate(LocalDate.now());
		card.setStatus(Status.ACTIVE);
		when(cardJpaRepository.findByFullCardNumber("1111222233334444")).thenReturn(Optional.of(card));

		CardDto dtoAfter = new CardDto(1L, null, null, BigDecimal.ZERO, null, "1111222233334444", LocalDate.now(), "", "", "0000", Status.BLOCKED);
		when(cardMapper.entityToDto(card)).thenReturn(dtoAfter);

		CardDto result = cardService.toggleCardStatus("1111222233334444");
		assertEquals(Status.BLOCKED, result.status());
		verify(cardJpaRepository).save(card);
	}
} 