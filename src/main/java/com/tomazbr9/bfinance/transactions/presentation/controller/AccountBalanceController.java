package com.tomazbr9.bfinance.transactions.presentation.controller;

import com.tomazbr9.bfinance.transactions.application.dto.AccountBalanceResponse;
import com.tomazbr9.bfinance.transactions.application.usecase.GetAccountBalanceUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountBalanceController {

    private final GetAccountBalanceUseCase getAccountBalanceUseCase;

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<AccountBalanceResponse> getBalance(
            @PathVariable UUID accountId,
            @RequestParam(required = false) LocalDate date
    ) {
        LocalDate referenceDate = date != null ? date : LocalDate.now();

        return ResponseEntity.ok(
                getAccountBalanceUseCase.execute(accountId, referenceDate)
        );
    }
}
