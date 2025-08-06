package com.banking.account.mapper;

import com.banking.account.dto.AccountCreationDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.entity.Account;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-23T08:56:28+0530",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.5 (JetBrains s.r.o.)"
)
@Component
public class AccountMapperImpl implements AccountMapper {

    @Override
    public Account toEntity(AccountCreationDto dto) {
        if ( dto == null ) {
            return null;
        }

        Account account = new Account();

        account.setBalance( dto.getInitialDeposit() );
        account.setUserId( dto.getUserId() );
        account.setAccountType( dto.getAccountType() );
        account.setCurrencyCode( dto.getCurrencyCode() );

        return account;
    }

    @Override
    public AccountResponseDto toResponseDto(Account account) {
        if ( account == null ) {
            return null;
        }

        AccountResponseDto accountResponseDto = new AccountResponseDto();

        accountResponseDto.setId( account.getId() );
        accountResponseDto.setAccountNumber( account.getAccountNumber() );
        accountResponseDto.setUserId( account.getUserId() );
        accountResponseDto.setAccountType( account.getAccountType() );
        accountResponseDto.setBalance( account.getBalance() );
        accountResponseDto.setStatus( account.getStatus() );
        accountResponseDto.setCurrencyCode( account.getCurrencyCode() );
        accountResponseDto.setInterestRate( account.getInterestRate() );
        accountResponseDto.setCreatedAt( account.getCreatedAt() );
        accountResponseDto.setUpdatedAt( account.getUpdatedAt() );

        return accountResponseDto;
    }
}
