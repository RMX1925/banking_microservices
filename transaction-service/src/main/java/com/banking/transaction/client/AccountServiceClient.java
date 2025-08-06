package com.banking.transaction.client;

import com.banking.transaction.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@FeignClient(name = "account-service", configuration = FeignConfig.class)
public interface AccountServiceClient {

    @GetMapping("/api/accounts/{id}")
    AccountDto getAccountById(@PathVariable("id") Long id);

    @GetMapping("/api/accounts/number/{accountNumber}")
    AccountDto getAccountByAccountNumber(@PathVariable("accountNumber") String accountNumber);

    @PostMapping("/api/accounts/{id}/credit")
    AccountDto creditAccount(@PathVariable("id") Long id, @RequestBody BalanceUpdateDto updateDto);

    @PostMapping("/api/accounts/{id}/debit")
    AccountDto debitAccount(@PathVariable("id") Long id, @RequestBody BalanceUpdateDto updateDto);

    @GetMapping("/api/accounts/{id}/balance")
    BigDecimal getAccountBalance(@PathVariable("id") Long id);
}
