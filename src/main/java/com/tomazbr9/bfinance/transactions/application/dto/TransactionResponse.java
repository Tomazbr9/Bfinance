package com.tomazbr9.bfinance.transactions.application.dto;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
public record TransactionResponse(UUID id, UUID accountId, UUID categoryId, String description, BigDecimal amount, LocalDate date, TransactionType type) {
    public static TransactionResponse from(FinancialTransaction t) {
        return new TransactionResponse(t.getId(), t.getAccountId(), t.getCategoryId(), t.getDescription(), t.getAmount(), t.getDate(), t.getType());
    }
}
