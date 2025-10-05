package com.bank_restmain.service;

import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.entity.enums.Type;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.mapper.TransactionMapper;
import com.bank_restmain.repository.jpa.CardJpaRepository;
import com.bank_restmain.repository.jpa.TransactionJpaRepository;
import com.bank_restmain.repository.redis.TransactionRedisRepository;
import com.bank_restmain.request.TransactionRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService extends AbstractService<TransactionDto, Transaction, TransactionRequest> {

    private TransactionJpaRepository transactionJpaRepository;
    private TransactionRedisRepository transactionRedisRepository;
    private CardJpaRepository cardJpaRepository;
    private TransactionMapper transactionMapper;

    /**
     * Сервис для работы с транзакциями.
     * Расширяет {@link AbstractService} и предоставляет методы для:
     * поиска транзакций по пользователю, удаления транзакций,
     * депозитов, снятия, оплат и переводов средств.
     */

    @Autowired
    public TransactionService(TransactionJpaRepository transactionJpaRepository,
                              TransactionRedisRepository transactionRedisRepository,
                              TransactionMapper transactionMapper) {
        super(transactionJpaRepository, transactionRedisRepository, Transaction.class, transactionMapper);
    }

    public List<TransactionDto> findByUserId(long userId) throws EntityNotFoundException {
        List<TransactionDto> cachedTransaction = transactionRedisRepository.findByUserId(userId);
        if (cachedTransaction != null) {
            return cachedTransaction;
        }
        List<Transaction> transaction = transactionJpaRepository.findByUserId(userId);
        List<TransactionDto> transactionDto = transaction.stream()
                .map(c -> transactionMapper.toDto(c))
                .collect(Collectors.toList());

        transactionDto.forEach(transactionRedisRepository::save);
        return transactionDto;
    }

    public List<TransactionDto> findByUserEmail(String userEmail) throws EntityNotFoundException {
        List<TransactionDto> cachedTransaction = transactionRedisRepository.findByUserEmail(userEmail);
        if (cachedTransaction != null) {
            return cachedTransaction;
        }
        List<Transaction> transaction = transactionJpaRepository.findByUserEmail(userEmail);
        List<TransactionDto> transactionDto = transaction.stream()
                .map(c -> transactionMapper.toDto(c))
                .collect(Collectors.toList());

        transactionDto.forEach(transactionRedisRepository::save);
        return transactionDto;
    }

    public void deleteTransactionByUserId(long userId) throws EntityNotFoundException {
        if (!transactionJpaRepository.existsByUserId(userId)) {
            throw new EntityNotFoundException();
        }
        transactionRedisRepository.deleteById(userId);
        transactionJpaRepository.deleteById(userId);
    }
    private Card getCardWithPinCheck(String cardNumber, String pinCode) {
        Card card = cardJpaRepository.findByFullCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Card Not Found"));

        if (!card.checkPin(pinCode)) {
            throw new IllegalArgumentException("Incorrect PIN code");
        }
        return card;
    }

    @Transactional
    public TransactionDto deposit(String cardNumber, TransactionRequest request) {
        Card card = getCardWithPinCheck(cardNumber, request.getPinCode());
        card.setBalance(card.getBalance().add(request.getAmount()));
        cardJpaRepository.save(card);

        Transaction tx = createTransaction(card, request.getAmount(), Type.DEPOSIT);
        return cacheAndReturn(tx);
    }

    @Transactional
    public TransactionDto withdraw(String fullCardNumber, TransactionRequest request) {
        Card card = getCardWithPinCheck(fullCardNumber, request.getPinCode());

        if (card.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        card.setBalance(card.getBalance().subtract(request.getAmount()));
        cardJpaRepository.save(card);

        Transaction tx = createTransaction(card, request.getAmount(), Type.WITHDRAW);
        return cacheAndReturn(tx);
    }

    @Transactional
    public TransactionDto payment(String fullCardNumber, TransactionRequest request) {
        Card card = cardJpaRepository.findByFullCardNumber(fullCardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Card Not Found"));

        if (request.getAmount().compareTo(BigDecimal.valueOf(3000)) > 0) {
            if (!card.checkPin(request.getPinCode())) {
                throw new IllegalArgumentException("Incorrect PIN code");
            }
        }

        if (card.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        card.setBalance(card.getBalance().subtract(request.getAmount()));
        cardJpaRepository.save(card);

        Transaction tx = createTransaction(card, request.getAmount(), Type.PAYMENT);
        return cacheAndReturn(tx);
    }

    @Transactional
    public TransactionDto transfer(String fromFullCardNumber, String toFullCardNumber, TransactionRequest request) {
        if (fromFullCardNumber.equals(toFullCardNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }

        Card fromCard = cardJpaRepository.findByFullCardNumber(fromFullCardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Sender card not found"));

        Card toCard = cardJpaRepository.findByFullCardNumber(toFullCardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Recipient card not found"));

        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));

        cardJpaRepository.save(fromCard);
        cardJpaRepository.save(toCard);

        Transaction tx = createTransaction(fromCard, request.getAmount(), Type.TRANSFER);
        return cacheAndReturn(tx);
    }

    private Transaction createTransaction(Card card, BigDecimal amount, Type type) {
        Transaction tx = new Transaction(); tx.setCard(card); tx.setAmount(amount);
        tx.setType(type);
        return transactionJpaRepository.save(tx);
    }

    private TransactionDto cacheAndReturn(Transaction tx) {
        TransactionDto dto = transactionMapper.toDto(tx);
        transactionRedisRepository.save(tx, tx.getId());
        return dto;
    }
}
