package com.bank_restmain.entity;

import com.bank_restmain.entity.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Card {

    @Id
    @GeneratedValue(generator = "card_seq", strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "card_seq", sequenceName = "card_sequence", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String userEmail;

    private BigDecimal balance;

    @Column(nullable = false, unique = true, length = 16)
    private String fullCardNumber;

    @Column(nullable = false)
    private LocalDate issueDate;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false, length = 3)
    private String cvv;

    @Column(nullable = false, length = 4)
    private String pinCode;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Transient
    public String getMaskedCardNumber() {
        if (fullCardNumber != null && fullCardNumber.length() == 16) {
            return "**** **** **** " + fullCardNumber.substring(12);
        }
        return null;
    }

    public Card(String fullCardNumber, LocalDate issueDate, String cvv, String pinCode) {
        this.fullCardNumber = fullCardNumber;
        this.issueDate = issueDate;
        this.expiryDate = issueDate.plusYears(5);
        this.cvv = cvv;
        this.pinCode = pinCode;
        this.status = Status.ACTIVE;
    }

    public void block() {
        if (status != Status.EXPIRED) {
            this.status = Status.BLOCKED;
        }
    }

    public void unblock() {
        if (status == Status.BLOCKED) {
            this.status = Status.ACTIVE;
        }
    }

    public void checkAndUpdateStatus() {
        if (LocalDate.now().isAfter(expiryDate)) {
            this.status = Status.EXPIRED;
        }
    }

    public boolean checkPin(String inputPin) {
        return this.pinCode != null && this.pinCode.equals(inputPin);
    }
}
