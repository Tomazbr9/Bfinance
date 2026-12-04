package com.tomazbr9.bfinance.transactions;

import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionDashboardReadTest {

    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final TransferRepository transfers = mock(TransferRepository.class);
    private final TransactionDashboardRead read = new TransactionDashboardRead(
            transactions, transfers
    );

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    @Test
    void onlyCountsIncomeAndExpenseWithinMonthToDate() {
        when(transactions.findAllByUserId(userId)).thenReturn(List.of(
                transaction("100.00", TransactionType.INCOME, date),
                transaction("25.00", TransactionType.EXPENSE, date.minusDays(1)),
                transaction("999.00", TransactionType.INCOME, date.plusDays(1)),
                transaction("300.00", TransactionType.EXPENSE, date.minusMonths(1))
        ));

        var totals = read.monthlyTotals(userId, date);

        assertEquals(new BigDecimal("100.00"), totals.income());
        assertEquals(new BigDecimal("25.00"), totals.expense());
    }

    @Test
    void listsTransfersAndTransactionsWithoutIncludingFutureMovements() {
        when(transactions.findAllByUserId(userId)).thenReturn(List.of(
                transaction("20.00", TransactionType.EXPENSE, date.minusDays(1)),
                transaction("10.00", TransactionType.INCOME, date.plusDays(1))
        ));

        when(transfers.findAllByUserId(userId)).thenReturn(List.of(
                Transfer.create(
                        userId, accountId, UUID.randomUUID(),
                        BigDecimal.TEN, date, "Poupança"
                )
        ));

        var result = read.recent(userId, date, 10);

        assertEquals(2, result.size());
        assertEquals("TRANSFER", result.getFirst().source());
        assertEquals("TRANSACTION", result.get(1).source());
    }

    private FinancialTransaction transaction(
            String amount,
            TransactionType type,
            LocalDate transactionDate
    ) {
        return FinancialTransaction.create(
                userId, accountId, categoryId, "Movimento",
                new BigDecimal(amount), transactionDate, type
        );
    }
}
