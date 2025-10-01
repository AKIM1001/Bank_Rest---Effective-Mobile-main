package com.bank_restmain.service;

import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.entity.enums.Type;
import com.bank_restmain.mapper.TransactionMapper;
import com.bank_restmain.repository.jpa.CardJpaRepository;
import com.bank_restmain.repository.jpa.TransactionJpaRepository;
import com.bank_restmain.repository.redis.TransactionRedisRepository;
import com.bank_restmain.request.TransactionRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
	@Mock
	private TransactionJpaRepository transactionJpaRepository;
	@Mock
	private TransactionRedisRepository transactionRedisRepository;
	@Mock
	private CardJpaRepository cardJpaRepository;
	@Mock
	private TransactionMapper transactionMapper;

	@InjectMocks
	private TransactionService transactionService;

	private Card buildCard(String number, String pin, BigDecimal balance) {
		Card c = new Card();
		c.setId(1L);
		c.setFullCardNumber(number);
		c.setPinCode(pin);
		c.setBalance(balance);
		c.setIssueDate(LocalDate.now());
		return c;
	}

	private TransactionRequest buildRequest(Card card, BigDecimal amount) {
		return new TransactionRequest(1L, 1L, 1L, null, amount, card, Type.DEPOSIT, null);
	}

	@Test
	void deposit_addsFunds_andSaves() {
		Card card = buildCard("1111", "0000", BigDecimal.valueOf(100));
		when(cardJpaRepository.findByFullCardNumber("1111")).thenReturn(java.util.Optional.of(card));
		Transaction saved = new Transaction(); saved.setId(9L); saved.setCard(card); saved.setAmount(BigDecimal.valueOf(50)); saved.setType(Type.DEPOSIT);
		when(transactionJpaRepository.save(any(Transaction.class))).thenReturn(saved);
		TransactionDto dto = new TransactionDto(9L, 1L, 1L, null, BigDecimal.valueOf(50), card, Type.DEPOSIT, null);
		when(transactionMapper.toDto(saved)).thenReturn(dto);

		TransactionRequest req = buildRequest(card, BigDecimal.valueOf(50));
		TransactionDto result = transactionService.deposit("1111", req);

		assertEquals(BigDecimal.valueOf(150), card.getBalance());
		verify(cardJpaRepository).save(card);
		assertEquals(dto, result);
		verify(transactionRedisRepository).save(saved, saved.getId());
	}

	@Test
	void withdraw_throwsOnInsufficientFunds() {
		Card card = buildCard("1111", "0000", BigDecimal.valueOf(10));
		when(cardJpaRepository.findByFullCardNumber("1111")).thenReturn(java.util.Optional.of(card));

		TransactionRequest req = buildRequest(card, BigDecimal.valueOf(50));
		assertThrows(IllegalStateException.class, () -> transactionService.withdraw("1111", req));
	}

	@Test
	void withdraw_ok_whenSufficient() {
		Card card = buildCard("1111", "0000", BigDecimal.valueOf(100));
		when(cardJpaRepository.findByFullCardNumber("1111")).thenReturn(java.util.Optional.of(card));
		Transaction saved = new Transaction(); saved.setId(9L); saved.setCard(card); saved.setAmount(BigDecimal.valueOf(40)); saved.setType(Type.WITHDRAW);
		when(transactionJpaRepository.save(any(Transaction.class))).thenReturn(saved);
		when(transactionMapper.toDto(saved)).thenReturn(new TransactionDto(9L, 1L, 1L, null, BigDecimal.valueOf(40), card, Type.WITHDRAW, null));

		TransactionDto out = transactionService.withdraw("1111", buildRequest(card, BigDecimal.valueOf(40)));
		assertEquals(BigDecimal.valueOf(60), card.getBalance());
		verify(cardJpaRepository).save(card);
	}

	@Test
	void payment_requiresPin_ifAmountAbove3000() {
		Card card = buildCard("1111", "0000", BigDecimal.valueOf(5000));
		when(cardJpaRepository.findByFullCardNumber("1111")).thenReturn(java.util.Optional.of(card));
		Card cardNoPin = buildCard("1111", "9999", BigDecimal.valueOf(5000));
		TransactionRequest reqWrongPin = buildRequest(cardNoPin, BigDecimal.valueOf(4000));
		assertThrows(IllegalArgumentException.class, () -> transactionService.payment("1111", reqWrongPin));
	}

	@Test
	void payment_ok_whenSufficient_andPinOk() {
		Card card = buildCard("1111", "0000", BigDecimal.valueOf(5000));
		when(cardJpaRepository.findByFullCardNumber("1111")).thenReturn(java.util.Optional.of(card));
		Transaction saved = new Transaction(); saved.setId(7L); saved.setCard(card); saved.setAmount(BigDecimal.valueOf(3500)); saved.setType(Type.PAYMENT);
		when(transactionJpaRepository.save(any(Transaction.class))).thenReturn(saved);
		when(transactionMapper.toDto(saved)).thenReturn(new TransactionDto(7L, 1L, 1L, null, BigDecimal.valueOf(3500), card, Type.PAYMENT, null));

		TransactionDto out = transactionService.payment("1111", buildRequest(card, BigDecimal.valueOf(3500)));
		assertEquals(BigDecimal.valueOf(1500), card.getBalance());
		verify(cardJpaRepository).save(card);
	}

	@Test
	void transfer_throws_onSameCard() {
		assertThrows(IllegalArgumentException.class, () -> transactionService.transfer("1111", "1111", buildRequest(null, BigDecimal.TEN)));
	}

	@Test
	void transfer_movesFunds_betweenCards() {
		Card from = buildCard("1111", "0000", BigDecimal.valueOf(100));
		Card to = buildCard("2222", "0000", BigDecimal.valueOf(10));
		when(cardJpaRepository.findByFullCardNumber("1111")).thenReturn(java.util.Optional.of(from));
		when(cardJpaRepository.findByFullCardNumber("2222")).thenReturn(java.util.Optional.of(to));
		Transaction saved = new Transaction(); saved.setId(8L); saved.setCard(from); saved.setAmount(BigDecimal.valueOf(25)); saved.setType(Type.TRANSFER);
		when(transactionJpaRepository.save(any(Transaction.class))).thenReturn(saved);
		when(transactionMapper.toDto(saved)).thenReturn(new TransactionDto(8L, 1L, 1L, null, BigDecimal.valueOf(25), from, Type.TRANSFER, null));

		TransactionDto out = transactionService.transfer("1111", "2222", buildRequest(from, BigDecimal.valueOf(25)));
		assertEquals(BigDecimal.valueOf(75), from.getBalance());
		assertEquals(BigDecimal.valueOf(35), to.getBalance());
		verify(cardJpaRepository).save(from);
		verify(cardJpaRepository).save(to);
	}
} 