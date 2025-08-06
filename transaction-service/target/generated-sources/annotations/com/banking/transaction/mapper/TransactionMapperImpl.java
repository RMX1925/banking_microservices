package com.banking.transaction.mapper;

import com.banking.transaction.dto.TransactionResponseDto;
import com.banking.transaction.entity.Transaction;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-06T12:14:17+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.42.50.v20250628-1110, environment: Java 21.0.7 (Eclipse Adoptium)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public TransactionResponseDto toResponseDto(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionResponseDto transactionResponseDto = new TransactionResponseDto();

        transactionResponseDto.setAmount( transaction.getAmount() );
        transactionResponseDto.setCreatedAt( transaction.getCreatedAt() );
        transactionResponseDto.setCurrencyCode( transaction.getCurrencyCode() );
        transactionResponseDto.setDescription( transaction.getDescription() );
        transactionResponseDto.setFromAccountId( transaction.getFromAccountId() );
        transactionResponseDto.setId( transaction.getId() );
        transactionResponseDto.setProcessedAt( transaction.getProcessedAt() );
        transactionResponseDto.setReferenceNumber( transaction.getReferenceNumber() );
        transactionResponseDto.setStatus( transaction.getStatus() );
        transactionResponseDto.setToAccountId( transaction.getToAccountId() );
        transactionResponseDto.setTransactionType( transaction.getTransactionType() );

        return transactionResponseDto;
    }
}
