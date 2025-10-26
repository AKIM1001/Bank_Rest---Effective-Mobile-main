package com.bank_restmain.controller;

import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.request.TransactionRequest;
import com.bank_restmain.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/transaction")
public class TransactionController extends AbstractController<TransactionDto, Transaction, TransactionRequest> {

    private final TransactionService transactionService;

    /**
     * REST-контроллер для работы с транзакциями.
     * <p>
     * Расширяет {@link AbstractController} и предоставляет эндпоинты для:
     * получения транзакций по пользователю, удаления транзакций,
     * а также выполнения операций депозита, снятия, оплаты и перевода средств.
     * </p>
     */
    @Autowired
    public TransactionController(TransactionService transactionService) {
        super(transactionService);
        this.transactionService = transactionService;
    }

    @GetMapping("/find/by-user-id/{userId}")
    public ResponseEntity<List<TransactionDto>> getTransactionsByUserId(@PathVariable long userId) {
        try {
            List<TransactionDto> transactions = transactionService.findByUserId(userId);
            if (transactions.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.ok(transactions);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/find/by-user-email/{userEmail}")
    public ResponseEntity<List<TransactionDto>> getTransactionsByUserEmail(@PathVariable String userEmail) {
        try {
            List<TransactionDto> transactions = transactionService.findByUserEmail(userEmail);
            if (transactions.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.ok(transactions);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/delete/by-user-id/{userId}")
    public ResponseEntity<String> deleteTransactionsByUserId(@PathVariable long userId) {
        try {
            transactionService.deleteTransactionByUserId(userId);
            return ResponseEntity.ok("Transactions deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No transactions found for userId: " + userId);
        }
    }

    @PostMapping("/{cardNumber}/deposit")
    public ResponseEntity<TransactionDto> deposit(
            @PathVariable String cardNumber,
            @RequestBody TransactionRequest request) {
        TransactionDto transaction = transactionService.deposit(cardNumber, request);
        return ResponseEntity.ok(transaction);
    }

    @PostMapping("/{cardNumber}/withdraw")
    public ResponseEntity<TransactionDto> withdraw(
            @PathVariable String cardNumber,
            @RequestBody TransactionRequest request) {
        TransactionDto transaction = transactionService.withdraw(cardNumber, request);
        return ResponseEntity.ok(transaction);
    }

    @PostMapping("/{cardNumber}/payment")
    public ResponseEntity<TransactionDto> payment(
            @PathVariable String cardNumber,
            @RequestBody TransactionRequest request) {
        TransactionDto transaction = transactionService.payment(cardNumber, request);
        return ResponseEntity.ok(transaction);
    }

    @PostMapping("/{fromCardNumber}/transfer/{toCardNumber}")
    public ResponseEntity<TransactionDto> transfer(
            @PathVariable String fromCardNumber,
            @PathVariable String toCardNumber,
            @RequestBody TransactionRequest request) {
        TransactionDto transaction = transactionService.transfer(fromCardNumber, toCardNumber, request);
        return ResponseEntity.ok(transaction);
    }
}
