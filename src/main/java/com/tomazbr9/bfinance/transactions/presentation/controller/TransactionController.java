package com.tomazbr9.bfinance.transactions.presentation.controller;

import com.tomazbr9.bfinance.transactions.application.command.CreateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.command.UpdateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransactionResponse;
import com.tomazbr9.bfinance.transactions.application.usecase.CreateTransactionUseCase;
import com.tomazbr9.bfinance.transactions.application.usecase.DeleteTransactionUseCase;
import com.tomazbr9.bfinance.transactions.application.usecase.GetTransactionUseCase;
import com.tomazbr9.bfinance.transactions.application.usecase.ListTransactionsUseCase;
import com.tomazbr9.bfinance.transactions.application.usecase.UpdateTransactionUseCase;
import com.tomazbr9.bfinance.transactions.presentation.request.CreateTransactionRequest;
import com.tomazbr9.bfinance.transactions.presentation.request.UpdateTransactionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final CreateTransactionUseCase createUseCase;
    private final ListTransactionsUseCase listUseCase;
    private final GetTransactionUseCase getUseCase;
    private final UpdateTransactionUseCase updateUseCase;
    private final DeleteTransactionUseCase deleteUseCase;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @RequestBody @Valid CreateTransactionRequest request
    ) {
        CreateTransactionCommand command = new CreateTransactionCommand(
                request.accountId(),
                request.categoryId(),
                request.description(),
                request.amount(),
                request.date(),
                request.type()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createUseCase.execute(command));
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> list() {
        return ResponseEntity.ok(listUseCase.execute());
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> get(@PathVariable UUID transactionId) {
        return ResponseEntity.ok(getUseCase.execute(transactionId));
    }

    @PutMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> update(
            @PathVariable UUID transactionId,
            @RequestBody @Valid UpdateTransactionRequest request
    ) {
        UpdateTransactionCommand command = new UpdateTransactionCommand(
                request.accountId(),
                request.categoryId(),
                request.description(),
                request.amount(),
                request.date(),
                request.type()
        );

        return ResponseEntity.ok(updateUseCase.execute(transactionId, command));
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> delete(@PathVariable UUID transactionId) {
        deleteUseCase.execute(transactionId);
        return ResponseEntity.noContent().build();
    }
}
