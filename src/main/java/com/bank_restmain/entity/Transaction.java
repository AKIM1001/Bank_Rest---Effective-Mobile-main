package com.bank_restmain.entity;

import com.bank_restmain.entity.enums.Type;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Transaction {

    @Id
    @GeneratedValue(generator = "transaction_seq", strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "transaction_seq", sequenceName = "transaction_sequence", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private Card card;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Column(columnDefinition = "timestamp DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime timeStamp;

}

