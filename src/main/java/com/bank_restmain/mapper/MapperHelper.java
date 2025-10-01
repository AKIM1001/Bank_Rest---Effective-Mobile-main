package com.bank_restmain.mapper;

import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.entity.User;
import com.bank_restmain.repository.jpa.CardJpaRepository;
import com.bank_restmain.repository.jpa.TransactionJpaRepository;
import com.bank_restmain.repository.jpa.UserJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class MapperHelper {
    private final UserJpaRepository userJpaRepository;
    private final CardJpaRepository cardJpaRepository;
    private final TransactionJpaRepository transactionJpaRepository;

    @Autowired
    public MapperHelper(UserJpaRepository userJpaRepository,
                        CardJpaRepository cardJpaRepository,
                        TransactionJpaRepository transactionJpaRepository) {
        this.userJpaRepository = userJpaRepository;
        this.cardJpaRepository = cardJpaRepository;
        this.transactionJpaRepository = transactionJpaRepository;
    }

    public Transaction getTransaction(Long id) throws EntityNotFoundException {
        return transactionJpaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public Card getCard(Long id) throws EntityNotFoundException {
        return cardJpaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public User getUser(Long id) throws EntityNotFoundException {
        if (Objects.isNull(id)) {
            return null;
        }

        return userJpaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public Long getUserId(User user) {
        if (Objects.isNull(user)) {
            return null;
        }

        return user.getId();
    }

    public Long getCardId(Card card) {
        return card.getId();
    }

    public Long getTransactionId(Transaction transaction) { return transaction.getId(); }
}
