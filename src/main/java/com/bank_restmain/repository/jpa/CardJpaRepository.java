package com.bank_restmain.repository.jpa;

import com.bank_restmain.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardJpaRepository extends JpaRepository<Card, Long> {
    List<Card> findByUserId(long id);
    List<Card> findByUserEmail(String userEmail);
    boolean existsByUserId(long userId);
    boolean existsByUserEmail(String userEmail);
    void deleteByUserEmail(String userEmail);
    Optional<Card> findByFullCardNumber(String fullCardNumber);
}
