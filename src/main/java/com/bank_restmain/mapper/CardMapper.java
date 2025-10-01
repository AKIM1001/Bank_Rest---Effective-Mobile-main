package com.bank_restmain.mapper;

import com.bank_restmain.dto.CardDto;
import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.entity.Card;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.request.CardRequest;
import com.bank_restmain.request.TransactionRequest;
import org.mapstruct.Mapper;
@Mapper(componentModel = "spring")
public interface CardMapper extends MapperContract<CardDto, Card, CardRequest> {
    CardDto entityToDto(Card card);
    Card requestToEntity(CardRequest cardRequest);
}
