package com.tomazbr9.bfinance.transactions.presentation.request;

import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateTransactionRequest(
        @NotNull UUID accountId,
        @NotNull UUID categoryId,
        @NotBlank @Size(max = 255) String description,
        @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal amount,
        @NotNull LocalDate date,
        @NotNull TransactionType type
) {
}
