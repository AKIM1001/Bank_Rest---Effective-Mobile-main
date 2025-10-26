package com.bank_restmain.controller;

import com.bank_restmain.dto.CardDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.repository.jpa.CardJpaRepository;
import com.bank_restmain.repository.redis.CardRedisRepository;
import com.bank_restmain.request.CardRequest;
import com.bank_restmain.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/card")
public class CardController extends AbstractController<CardDto, Card, CardRequest> {

    private final CardService cardService;

    /**
     * REST-контроллер для работы с банковскими картами.
     * <p>
     * Расширяет {@link AbstractController} и предоставляет эндпоинты для:
     * получения карт по номеру, пользователю или email,
     * удаления карт, а также изменения статуса карты.
     * </p>
     */
    @Autowired
    public CardController(CardJpaRepository cardJpaRepository,
                          CardRedisRepository cardRedisRepository,
                          CardService cardService) {
        super(cardService);
        this.cardService = cardService;
    }

    @GetMapping("/find/by-number/{fullCardNumber}")
    public ResponseEntity<CardDto> findByFullCardNumber(@PathVariable String fullCardNumber)
            throws EntityNotFoundException {
        CardDto cardDto = cardService.findByFullCardNumber(fullCardNumber);
        return ResponseEntity.ok(cardDto);
    }

    @GetMapping("/find/by-user-id/{userId}")
    public ResponseEntity<List<CardDto>> getCardsByUserId(@PathVariable long userId) {
        try {
            List<CardDto> cards = cardService.findByUserId(userId);
            if (cards.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.ok(cards);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/find/by-user-email/{userEmail}")
    public ResponseEntity<List<CardDto>> getCardsByUserEmail(@PathVariable String userEmail) {
        try {
            List<CardDto> cards = cardService.findByUserEmail(userEmail);
            if (cards.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.ok(cards);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/delete/by-user-id/{userId}")
    public ResponseEntity<String> deleteCardByUserId(@PathVariable long userId) {
        try {
            cardService.deleteCardByUserId(userId);
            return ResponseEntity.ok("Card deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Card not found for userId: " + userId);
        }
    }

    @DeleteMapping("/delete/by-user-email/{userEmail}")
    public ResponseEntity<String> deleteCardByUserEmail(@PathVariable String userEmail) {
        try {
            cardService.deleteCardByUserEmail(userEmail);
            return ResponseEntity.ok("Card deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Card not found for userEmail: " + userEmail);
        }
    }

    @PutMapping("/toggle-status/{fullCardNumber}")
    public ResponseEntity<CardDto> toggleCardStatus(@PathVariable String fullCardNumber) {
        CardDto updatedCard = cardService.toggleCardStatus(fullCardNumber);
        return ResponseEntity.ok(updatedCard);
    }
}
