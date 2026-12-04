package com.tomazbr9.bfinance.transactions.application.command;

import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateTransactionCommand(
        UUID accountId,
        UUID categoryId,
        String description,
        BigDecimal amount,
        LocalDate date,
        TransactionType type
) {
}
