package com.bank_restmain.controller;

import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.entity.enums.Type;
import com.bank_restmain.request.TransactionRequest;
import com.bank_restmain.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WithMockUser
class TransactionControllerUnitTest {
	private TransactionService transactionService;
	private TransactionController controller;

	@BeforeEach
	void setUp() {
		transactionService = Mockito.mock(TransactionService.class);
		controller = new TransactionController(transactionService);
	}

	@Test
	void deposit_returnsOk() {
		when(transactionService.deposit(any(), any())).thenReturn(new TransactionDto(1L, 1L, 1L, null, BigDecimal.TEN, null, Type.DEPOSIT, null));
		ResponseEntity<?> resp = controller.deposit("1111", new TransactionRequest(1L,1L,1L,null,BigDecimal.TEN,null,Type.DEPOSIT,null));
		assertEquals(200, resp.getStatusCode().value());
	}

	@Test
	void withdraw_returnsOk() {
		when(transactionService.withdraw(any(), any())).thenReturn(new TransactionDto(1L, 1L, 1L, null, BigDecimal.TEN, null, Type.WITHDRAW, null));
		ResponseEntity<?> resp = controller.withdraw("1111", new TransactionRequest(1L,1L,1L,null,BigDecimal.TEN,null,Type.WITHDRAW,null));
		assertEquals(200, resp.getStatusCode().value());
	}

	@Test
	void payment_returnsOk() {
		when(transactionService.payment(any(), any())).thenReturn(new TransactionDto(1L, 1L, 1L, null, BigDecimal.TEN, null, Type.PAYMENT, null));
		ResponseEntity<?> resp = controller.payment("1111", new TransactionRequest(1L,1L,1L,null,BigDecimal.TEN,null,Type.PAYMENT,null));
		assertEquals(200, resp.getStatusCode().value());
	}

	@Test
	void transfer_returnsOk() {
		when(transactionService.transfer(any(), any(), any())).thenReturn(new TransactionDto(1L, 1L, 1L, null, BigDecimal.TEN, null, Type.TRANSFER, null));
		ResponseEntity<?> resp = controller.transfer("1111", "2222", new TransactionRequest(1L,1L,1L,null,BigDecimal.TEN,null,Type.TRANSFER,null));
		assertEquals(200, resp.getStatusCode().value());
	}
} 