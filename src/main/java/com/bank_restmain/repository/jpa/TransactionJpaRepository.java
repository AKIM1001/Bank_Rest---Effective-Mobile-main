package com.bank_restmain.repository.jpa;

import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionJpaRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(long userId);
    List<Transaction> findByUserEmail(String userEmail);
    boolean existsByUserId(long userId);
}
