package com.tomazbr9.bfinance.transactions;

import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Read-only dashboard facade. Transfers are not income or expenses.
 */
@Service
public class TransactionDashboardRead {

    private final TransactionRepository transactions;
    private final TransferRepository transfers;

    public TransactionDashboardRead(
            TransactionRepository transactions,
            TransferRepository transfers
    ) {
        this.transactions = transactions;
        this.transfers = transfers;
    }

    @Transactional(readOnly = true)
    public MonthlyTotals monthlyTotals(UUID userId, LocalDate referenceDate) {
        LocalDate start = referenceDate.withDayOfMonth(1);
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (FinancialTransaction transaction : transactions.findAllByUserId(userId)) {
            if (transaction.getDate().isBefore(start)
                    || transaction.getDate().isAfter(referenceDate)) {
                continue;
            }

            if (transaction.getType() == TransactionType.INCOME) {
                income = income.add(transaction.getAmount());
            } else {
                expense = expense.add(transaction.getAmount());
            }
        }

        return new MonthlyTotals(income, expense);
    }

    @Transactional(readOnly = true)
    public List<Movement> recent(UUID userId, LocalDate referenceDate, int limit) {
        List<Movement> recent = new ArrayList<>();

        for (FinancialTransaction transaction : transactions.findAllByUserId(userId)) {
            if (!transaction.getDate().isAfter(referenceDate)) {
                recent.add(new Movement(
                        transaction.getId(),
                        "TRANSACTION",
                        transaction.getType().name(),
                        transaction.getDate(),
                        transaction.getAmount(),
                        transaction.getDescription(),
                        transaction.getAccountId(),
                        null
                ));
            }
        }

        for (Transfer transfer : transfers.findAllByUserId(userId)) {
            if (!transfer.getDate().isAfter(referenceDate)) {
                recent.add(new Movement(
                        transfer.getId(),
                        "TRANSFER",
                        "TRANSFER",
                        transfer.getDate(),
                        transfer.getAmount(),
                        transfer.getDescription(),
                        transfer.getSourceAccountId(),
                        transfer.getDestinationAccountId()
                ));
            }
        }

        return recent.stream()
                .sorted(Comparator.comparing(Movement::date).reversed()
                        .thenComparing(Movement::id))
                .limit(limit)
                .toList();
    }

    public record MonthlyTotals(BigDecimal income, BigDecimal expense) {
    }

    public record Movement(
            UUID id,
            String source,
            String type,
            LocalDate date,
            BigDecimal amount,
            String description,
            UUID accountId,
            UUID destinationAccountId
    ) {
    }
}
