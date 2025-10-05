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

    @GetMapping("/find/{fullCardName}")
    public ResponseEntity<CardDto> findById(@PathVariable String fullCardName) throws EntityNotFoundException {
        CardDto cardDto = cardService.findByFullCardNumber(fullCardName);
        return ResponseEntity.ok(cardDto);
    }

    @GetMapping("/find/{userId}")
    public ResponseEntity<?> getCardByUserId(@PathVariable long userId) {
        try {
            List<CardDto> card = cardService.findByUserId(userId);
            if (card.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No cards found for userId: " + userId);
            }
            return ResponseEntity.ok(card);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found or no cards available for userId: " + userId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving cards");
        }
    }

    @GetMapping("/find/{userEmail}")
    public ResponseEntity<?> getCardByUserEmail(@PathVariable String  userEmail) {
        try {
            List<CardDto> card = cardService.findByUserEmail(userEmail);
            if (card.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No cards found for userEmail: " + userEmail);
            }
            return ResponseEntity.ok(card);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found or no cards available for userEmail: " + userEmail);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving cards");
        }
    }

    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<String> deleteCardByUserId(@PathVariable long userId) {
        try {
            cardService.deleteCardByUserId(userId);
            return ResponseEntity.ok("Card deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found for userId: " + userId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting card");
        }
    }

    @DeleteMapping("/delete/{userEmail}")
    public ResponseEntity<String> deleteCardByUserEmail(@PathVariable String userEmail) {
        try {
            cardService.deleteCardByUserEmail(userEmail);
            return ResponseEntity.ok("Card deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found for userEmail: " + userEmail);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting card");
        }
    }

    @PutMapping("/toggle-status")
    public ResponseEntity<CardDto> toggleCardStatus(@PathVariable String fullCardNumber) {
        CardDto updatedCard = cardService.toggleCardStatus(fullCardNumber);
        return ResponseEntity.ok(updatedCard);
    }
}
