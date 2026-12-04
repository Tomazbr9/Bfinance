package com.tomazbr9.bfinance.transactions.domain.repository;

import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {

    FinancialTransaction save(FinancialTransaction transaction);

    FinancialTransaction update(FinancialTransaction transaction);

    Optional<FinancialTransaction> findByIdAndUserId(UUID id, UUID userId);

    List<FinancialTransaction> findAllByUserId(UUID userId);

    BigDecimal sumByAccountAndTypeUntil(
            UUID accountId,
            UUID userId,
            TransactionType type,
            LocalDate referenceDate
    );
}
