package com.tomazbr9.bfinance.transactions.presentation.request;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
public record CreateTransactionRequest(@NotNull UUID accountId,
@NotNull UUID categoryId,
@NotBlank String description,
@NotNull
@DecimalMin(value = "0.00", inclusive = false) BigDecimal amount,
@NotNull LocalDate date,
@NotNull TransactionType type) {
}
