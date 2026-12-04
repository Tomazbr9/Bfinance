package com.tomazbr9.bfinance.transactions.presentation.controller;
import com.tomazbr9.bfinance.transactions.application.command.CreateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransactionResponse;
import com.tomazbr9.bfinance.transactions.application.usecase.*;
import com.tomazbr9.bfinance.transactions.presentation.request.CreateTransactionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final CreateTransactionUseCase createUseCase;
    private final ListTransactionsUseCase listUseCase;
    private final GetTransactionUseCase getUseCase;
    @PostMapping
    public ResponseEntity<TransactionResponse> create(@RequestBody @Valid CreateTransactionRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createUseCase.execute(new CreateTransactionCommand(r.accountId(), r.categoryId(), r.description(), r.amount(), r.date(), r.type())));
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> list() {
        return ResponseEntity.ok(listUseCase.execute());
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> get(@PathVariable UUID transactionId) {
        return ResponseEntity.ok(getUseCase.execute(transactionId));
    }
}
