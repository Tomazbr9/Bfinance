package com.tomazbr9.bfinance.investments.presentation;

import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateInvestmentMovementRequest(
        @NotNull UUID accountId,
        @NotNull InvestmentMovementType type,
        @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal amount,
        @NotNull LocalDate date
) {
}
