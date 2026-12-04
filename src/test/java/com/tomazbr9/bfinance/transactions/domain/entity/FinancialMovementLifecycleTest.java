package com.tomazbr9.bfinance.transactions.domain.entity;

import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FinancialMovementLifecycleTest {

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final UUID destinationId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    @Test
    void updatesTransactionWhileKeepingIdentityAndOwner() {
        FinancialTransaction original = FinancialTransaction.create(
                userId, accountId, categoryId, "Aluguel",
                new BigDecimal("500.00"), date, TransactionType.EXPENSE
        );

        FinancialTransaction updated = original.update(
                accountId, categoryId, "Salário",
                new BigDecimal("1500.00"), date.plusDays(1), TransactionType.INCOME
        );

        assertEquals(original.getId(), updated.getId());
        assertEquals(userId, updated.getUserId());
        assertEquals(TransactionType.INCOME, updated.getType());
        assertEquals("Salário", updated.getDescription());
        assertEquals(new BigDecimal("1500.00"), updated.getAmount());
        assertEquals(TransactionType.EXPENSE, original.getType());
    }

    @Test
    void deletedTransactionCannotBeModifiedAgain() {
        FinancialTransaction transaction = FinancialTransaction.create(
                userId, accountId, categoryId, "Aluguel",
                BigDecimal.TEN, date, TransactionType.EXPENSE
        ).markDeleted();

        assertTrue(transaction.isDeleted());

        assertThrows(IllegalStateException.class, () ->
                transaction.update(
                        accountId, categoryId, "Outra", BigDecimal.TEN,
                        date, TransactionType.INCOME
                )
        );

        assertThrows(IllegalStateException.class, transaction::markDeleted);
    }

    @Test
    void updatesTransferWhilePreservingIdentity() {
        Transfer transfer = Transfer.create(
                userId, accountId, destinationId, BigDecimal.TEN, date, "Original"
        );

        Transfer updated = transfer.update(
                destinationId, accountId, new BigDecimal("25.00"),
                date.plusDays(1), "Atualizada"
        );

        assertEquals(transfer.getId(), updated.getId());
        assertEquals(userId, updated.getUserId());
        assertEquals(destinationId, updated.getSourceAccountId());
        assertEquals(new BigDecimal("25.00"), updated.getAmount());
    }

    @Test
    void deletedTransferCannotBeModifiedAgain() {
        Transfer transfer = Transfer.create(
                userId, accountId, destinationId, BigDecimal.ONE, date, null
        ).markDeleted();

        assertTrue(transfer.isDeleted());

        assertThrows(IllegalStateException.class, () ->
                transfer.update(
                        accountId, destinationId, BigDecimal.TEN, date, null
                )
        );

        assertThrows(IllegalStateException.class, transfer::markDeleted);
    }
}
