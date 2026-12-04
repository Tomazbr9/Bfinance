package com.tomazbr9.bfinance.transactions.presentation.controller;

import com.tomazbr9.bfinance.transactions.application.command.CreateTransferCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransferResponse;
import com.tomazbr9.bfinance.transactions.application.usecase.CreateTransferUseCase;
import com.tomazbr9.bfinance.transactions.application.usecase.GetTransferUseCase;
import com.tomazbr9.bfinance.transactions.application.usecase.ListTransfersUseCase;
import com.tomazbr9.bfinance.transactions.presentation.request.CreateTransferRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final CreateTransferUseCase createTransferUseCase;
    private final ListTransfersUseCase listTransfersUseCase;
    private final GetTransferUseCase getTransferUseCase;

    @PostMapping
    public ResponseEntity<TransferResponse> create(@RequestBody @Valid CreateTransferRequest request) {
        CreateTransferCommand command = new CreateTransferCommand(
                request.sourceAccountId(),
                request.destinationAccountId(),
                request.amount(),
                request.date(),
                request.description()
        );

        TransferResponse response = createTransferUseCase.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TransferResponse>> list() {
        return ResponseEntity.ok(listTransfersUseCase.execute());
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponse> get(@PathVariable UUID transferId) {
        return ResponseEntity.ok(getTransferUseCase.execute(transferId));
    }
}
