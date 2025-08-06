package com.banking.transaction.mapper;

import com.banking.transaction.dto.TransactionResponseDto;
import com.banking.transaction.entity.Transaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    TransactionResponseDto toResponseDto(Transaction transaction);
}
