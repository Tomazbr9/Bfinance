package com.tomazbr9.bfinance.transactions.application.dto;

import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransferResponse(
        UUID id,
        UUID sourceAccountId,
        UUID destinationAccountId,
        BigDecimal amount,
        LocalDate date,
        String description
) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getSourceAccountId(),
                transfer.getDestinationAccountId(),
                transfer.getAmount(),
                transfer.getDate(),
                transfer.getDescription()
        );
    }
}
