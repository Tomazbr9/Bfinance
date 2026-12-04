package com.tomazbr9.bfinance.dashboard.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DashboardResponse(
        LocalDate referenceDate,
        LocalDate monthStart,
        BigDecimal accountsBalance,
        BigDecimal monthlyIncome,
        BigDecimal monthlyExpense,
        BigDecimal monthlyResult,
        BigDecimal investedBalance,
        BigDecimal totalPatrimony,
        List<AccountBalance> accounts,
        List<RecentMovement> recentMovements
) {

    public record AccountBalance(
            UUID accountId,
            String accountName,
            BigDecimal balance
    ) {
    }

    public record RecentMovement(
            UUID id,
            String source,
            String type,
            LocalDate date,
            BigDecimal amount,
            String description,
            UUID accountId,
            UUID destinationAccountId,
            UUID investmentId
    ) {
    }
}
