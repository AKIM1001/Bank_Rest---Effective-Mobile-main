package com.bank_restmain.service;

import com.bank_restmain.dto.CardDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.enums.Status;
import com.bank_restmain.exception.EntityNotFoundException;
import com.bank_restmain.mapper.CardMapper;
import com.bank_restmain.repository.jpa.CardJpaRepository;
import com.bank_restmain.repository.redis.CardRedisRepository;
import com.bank_restmain.request.CardRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с банковскими картами.
 * <p>
 * Расширяет {@link AbstractService} и предоставляет методы для:
 * поиска карт по пользователю или email, поиска по полному номеру карты,
 * удаления карт и переключения статуса карты.
 */

@Service
public class CardService extends AbstractService<CardDto, Card, CardRequest> {

    private CardJpaRepository cardJpaRepository;
    private CardRedisRepository cardRedisRepository;
    private CardMapper cardMapper;

    @Autowired
    public CardService(CardJpaRepository cardJpaRepository,
                       CardRedisRepository cardRedisRepository,
                       CardMapper cardMapper) {
        super(cardJpaRepository, cardRedisRepository, Card.class,  cardMapper);
    }

    public List<CardDto> findByUserId(long userId) throws EntityNotFoundException {
        List<CardDto> cachedCard = cardRedisRepository.findByUserId(userId);
        if (cachedCard != null) {
            return cachedCard;
        }
        List<Card> card = cardJpaRepository.findByUserId(userId);
        List<CardDto> cardDto = card.stream()
                .map(c -> cardMapper.toDto(c))
                .collect(Collectors.toList());

        cardDto.forEach(cardRedisRepository::save);
        return cardDto;
    }

    public List<CardDto> findByUserEmail(String userEmail) throws EntityNotFoundException {
        List<CardDto> cachedCard = cardRedisRepository.findByUserEmail(userEmail);
        if (cachedCard != null) {
            return cachedCard;
        }
        List<Card> card = cardJpaRepository.findByUserEmail(userEmail);
        List<CardDto> cardDto = card.stream()
                .map(c -> cardMapper.toDto(c))
                .collect(Collectors.toList());

        cardDto.forEach(cardRedisRepository::save);
        return cardDto;
    }

    public CardDto findByFullCardNumber(String fullCardNumber) throws EntityNotFoundException {
        CardDto cachedCard = cardRedisRepository.findByFullCardNumber(fullCardNumber);
        if(cachedCard != null) {
            return cachedCard;
        }
        Card card = cardJpaRepository.findByFullCardNumber(fullCardNumber).orElseThrow(EntityNotFoundException::new);
        CardDto cardDto = cardMapper.entityToDto(card);
        cardRedisRepository.save(cardDto);

        return cardDto;
    }

    public void deleteCardByUserId(long userId) throws EntityNotFoundException {
        if (!cardJpaRepository.existsByUserId(userId)) {
            throw new EntityNotFoundException();
        }
        cardRedisRepository.deleteById(userId);
        cardJpaRepository.deleteById(userId);
    }

    public void deleteCardByUserEmail(String userEmail) throws EntityNotFoundException {
        if (!cardJpaRepository.existsByUserEmail(userEmail)) {
            throw new EntityNotFoundException();
        }
        cardJpaRepository.deleteByUserEmail(userEmail);
        cardRedisRepository.deleteCardByUserEmail(userEmail);
    }

    @Transactional
    public CardDto toggleCardStatus(String fullCardNumber) {
        Card card = cardJpaRepository.findByFullCardNumber(fullCardNumber)
                .orElseThrow(() -> new EntityNotFoundException("Card not found with number: " + fullCardNumber));

        if (card.getStatus() == Status.ACTIVE) {
            card.setStatus(Status.BLOCKED);
        } else {
            card.setStatus(Status.ACTIVE);
        }

        cardJpaRepository.save(card);


        return cardMapper.entityToDto(card);
    }


}
