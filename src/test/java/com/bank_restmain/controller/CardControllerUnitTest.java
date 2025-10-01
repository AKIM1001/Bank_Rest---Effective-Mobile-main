package com.bank_restmain.controller;

import com.bank_restmain.dto.CardDto;
import com.bank_restmain.entity.enums.Status;
import com.bank_restmain.service.CardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@WithMockUser
class CardControllerUnitTest {
	private CardService cardService;
	private CardController controller;

	@BeforeEach
	void setUp() {
		cardService = Mockito.mock(CardService.class);
		controller = new CardController(null, null, cardService);
	}

	@Test
	void findById_returnsOk() {
		CardDto dto = new CardDto(1L, 1L, "e", BigDecimal.ONE, null, "1111", LocalDate.now(), "", "", "0000", Status.ACTIVE);
		when(cardService.findByFullCardNumber("1111")).thenReturn(dto);
		ResponseEntity<CardDto> resp = controller.findById("1111");
		assertEquals(200, resp.getStatusCode().value());
		assertEquals(dto, resp.getBody());
	}

	@Test
	void getCardByUserId_returns404_whenEmpty() {
		when(cardService.findByUserId(1L)).thenReturn(Collections.emptyList());
		ResponseEntity<?> resp = controller.getCardByUserId(1L);
		assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
	}

	@Test
	void getCardByUserId_returnsOk_whenFound() {
		when(cardService.findByUserId(1L)).thenReturn(List.of(new CardDto(1L, 1L, "e", BigDecimal.ONE, null, "1111", LocalDate.now(), "", "", "0000", Status.ACTIVE)));
		ResponseEntity<?> resp = controller.getCardByUserId(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
	}

	@Test
	void deleteCardByUserEmail_returnsOk() {
		ResponseEntity<String> resp = controller.deleteCardByUserEmail("u@e");
		assertEquals(200, resp.getStatusCode().value());
		verify(cardService).deleteCardByUserEmail("u@e");
	}
} 