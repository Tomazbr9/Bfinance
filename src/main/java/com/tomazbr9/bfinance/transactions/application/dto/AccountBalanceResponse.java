package com.tomazbr9.bfinance.transactions.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AccountBalanceResponse(
        UUID accountId,
        LocalDate referenceDate,
        BigDecimal initialBalance,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal totalIncomingTransfers,
        BigDecimal totalOutgoingTransfers,
        BigDecimal totalApplications,
        BigDecimal totalRedemptions,
        BigDecimal balance
) {
}
