package com.tomazbr9.bfinance.investments.presentation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateInvestmentRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @DecimalMin(value = "0") BigDecimal initialAmount
) {
}
