package com.bank_restmain.mapper;

import com.bank_restmain.dto.TransactionDto;
import com.bank_restmain.entity.Transaction;
import com.bank_restmain.request.TransactionRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionMapper extends MapperContract<TransactionDto, Transaction, TransactionRequest> {
    TransactionDto entityToDto(Transaction transaction);
    Transaction requestToEntity(TransactionRequest transactionRequest);
}
