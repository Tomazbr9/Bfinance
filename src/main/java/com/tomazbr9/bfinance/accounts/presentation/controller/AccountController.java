package com.tomazbr9.bfinance.accounts.presentation.controller;

import com.tomazbr9.bfinance.accounts.application.command.CreateAccountCommand;
import com.tomazbr9.bfinance.accounts.application.command.UpdateAccountCommand;
import com.tomazbr9.bfinance.accounts.application.dto.AccountResponse;
import com.tomazbr9.bfinance.accounts.application.usecase.CreateAccountUseCase;
import com.tomazbr9.bfinance.accounts.application.usecase.DeleteAccountUseCase;
import com.tomazbr9.bfinance.accounts.application.usecase.GetAccountUseCase;
import com.tomazbr9.bfinance.accounts.application.usecase.ListAccountsUseCase;
import com.tomazbr9.bfinance.accounts.application.usecase.UpdateAccountUseCase;
import com.tomazbr9.bfinance.accounts.presentation.request.CreateAccountRequest;
import com.tomazbr9.bfinance.accounts.presentation.request.UpdateAccountRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/account")
@RequiredArgsConstructor
public class AccountController {
    private final CreateAccountUseCase createAccountUseCase;
    private final DeleteAccountUseCase deleteAccountUseCase;
    private final GetAccountUseCase getAccountUseCase;
    private final ListAccountsUseCase listAccountsUseCase;
    private final UpdateAccountUseCase updateAccountUseCase;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody @Valid CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createAccountUseCase.execute(new CreateAccountCommand(request.name(), request.initialBalance())));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccounts() {
        return ResponseEntity.ok(listAccountsUseCase.execute());
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(getAccountUseCase.execute(accountId));
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable UUID accountId, @RequestBody @Valid UpdateAccountRequest request) {
        return ResponseEntity.ok(updateAccountUseCase.execute(
                accountId, new UpdateAccountCommand(request.name(), request.initialBalance())));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable UUID accountId) {
        deleteAccountUseCase.execute(accountId);
        return ResponseEntity.noContent().build();
    }
}
