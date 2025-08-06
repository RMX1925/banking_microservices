package com.banking.account.mapper;

import com.banking.account.dto.AccountCreationDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accountNumber", ignore = true)
    @Mapping(target = "balance", source = "initialDeposit")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "interestRate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Account toEntity(AccountCreationDto dto);

    AccountResponseDto toResponseDto(Account account);
}
