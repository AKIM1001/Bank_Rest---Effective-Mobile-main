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
     */

    @Autowired
    public TransactionController(
                                 TransactionService transactionService) {
        super(transactionService);
        this.transactionService = transactionService;
    }

    @GetMapping("/find/{userId}")
    public ResponseEntity<?> getTransactionByUserId(@PathVariable long userId) {
        try {
            List<TransactionDto> transaction = transactionService.findByUserId(userId);
            if (transaction.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No transactions found for userId: " + userId);
            }
            return ResponseEntity.ok(transaction);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found or no transactions available for userId: " + userId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving transactions");
        }
    }

    @GetMapping("/find/{userEmail}")
    public ResponseEntity<?> getTransactionByUserEmail(@PathVariable String userEmail) {
        try {
            List<TransactionDto> transaction = transactionService.findByUserEmail(userEmail);
            if (transaction.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No transactions found for userEmail: " + userEmail);
            }
            return ResponseEntity.ok(transaction);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found or no transactions available for userEmail: " + userEmail);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving transactions");
        }
    }

    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<String> deleteTransactionByUserId(@PathVariable long userId) {
        try {
            transactionService.deleteTransactionByUserId(userId);
            return ResponseEntity.ok("Transaction deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Transaction not found for userId: " + userId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting transaction");
        }
    }
    @PostMapping("/{cardNumber}/deposit")
    public ResponseEntity<?> deposit(@PathVariable String cardNumber,
                                     @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.deposit(cardNumber, request));
    }

    @PostMapping("/{cardNumber}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable String cardNumber,
                                      @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.withdraw(cardNumber, request));
    }

    @PostMapping("/{cardNumber}/payment")
    public ResponseEntity<?> payment(@PathVariable String cardNumber,
                                     @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.payment(cardNumber, request));
    }

    @PostMapping("/{fromCardNumber}/transfer/{toCardNumber}")
    public ResponseEntity<?> transfer(@PathVariable String fromCardNumber,
                                      @PathVariable String toCardNumber,
                                      @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.transfer(fromCardNumber, toCardNumber, request));
    }
}
