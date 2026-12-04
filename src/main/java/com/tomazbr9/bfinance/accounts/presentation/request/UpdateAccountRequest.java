package com.tomazbr9.bfinance.accounts.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateAccountRequest(
        @NotBlank String name,
        @NotNull BigDecimal initialBalance
) {
}
