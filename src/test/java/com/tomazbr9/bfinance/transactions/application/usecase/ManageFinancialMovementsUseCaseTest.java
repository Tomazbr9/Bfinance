package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.categories.CategoryLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.UpdateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.command.UpdateTransferCommand;
import com.tomazbr9.bfinance.transactions.application.exception.TransactionNotFoundException;
import com.tomazbr9.bfinance.transactions.application.exception.TransferNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ManageFinancialMovementsUseCaseTest {

    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final TransferRepository transfers = mock(TransferRepository.class);
    private final AccountLookup accounts = mock(AccountLookup.class);
    private final CategoryLookup categories = mock(CategoryLookup.class);
    private final CurrentUserProvider currentUser = mock(CurrentUserProvider.class);

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final UUID otherAccountId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    private FinancialTransaction existingTransaction() {
        return FinancialTransaction.create(
                userId, accountId, categoryId, "Compra",
                new BigDecimal("10.00"), date, TransactionType.EXPENSE
        );
    }

    private Transfer existingTransfer() {
        return Transfer.create(
                userId, accountId, otherAccountId,
                new BigDecimal("20.00"), date, "Reserva"
        );
    }

    @BeforeEach
    void setUp() {
        when(currentUser.getCurrentUserId()).thenReturn(userId);
    }

    @Test
    void updatesOwnedTransactionWithoutChangingIdentity() {
        FinancialTransaction original = existingTransaction();

        when(transactions.findByIdAndUserId(original.getId(), userId))
                .thenReturn(Optional.of(original));

        when(accounts.belongsTo(otherAccountId, userId)).thenReturn(true);
        when(categories.belongsTo(categoryId, userId)).thenReturn(true);
        when(transactions.update(any(FinancialTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var command = new UpdateTransactionCommand(
                otherAccountId, categoryId, "Pagamento", new BigDecimal("50.00"),
                date.plusDays(1), TransactionType.EXPENSE
        );

        var result = new UpdateTransactionUseCase(
                transactions, accounts, categories, currentUser
        ).execute(original.getId(), command);

        assertEquals(original.getId(), result.id());
        assertEquals(otherAccountId, result.accountId());
        assertEquals(new BigDecimal("50.00"), result.amount());
        verify(transactions).update(argThat(transaction ->
                transaction.getUserId().equals(userId) && !transaction.isDeleted()
        ));
    }

    @Test
    void cannotUpdateTransactionOwnedByAnotherUser() {
        UUID transactionId = UUID.randomUUID();

        assertThrows(TransactionNotFoundException.class, () ->
                new UpdateTransactionUseCase(
                        transactions, accounts, categories, currentUser
                ).execute(
                        transactionId,
                        new UpdateTransactionCommand(
                                accountId, categoryId, "Compra", BigDecimal.ONE,
                                date, TransactionType.EXPENSE
                        )
                )
        );

        verify(transactions, never()).update(any());
    }

    @Test
    void rejectsTransactionUpdateWithForeignAccount() {
        FinancialTransaction transaction = existingTransaction();

        when(transactions.findByIdAndUserId(transaction.getId(), userId))
                .thenReturn(Optional.of(transaction));

        assertThrows(IllegalArgumentException.class, () ->
                new UpdateTransactionUseCase(
                        transactions, accounts, categories, currentUser
                ).execute(
                        transaction.getId(),
                        new UpdateTransactionCommand(
                                otherAccountId, categoryId, "Compra", BigDecimal.ONE,
                                date, TransactionType.EXPENSE
                        )
                )
        );

        verify(transactions, never()).update(any());
    }

    @Test
    void logicallyDeletesTransaction() {
        FinancialTransaction transaction = existingTransaction();

        when(transactions.findByIdAndUserId(transaction.getId(), userId))
                .thenReturn(Optional.of(transaction));

        new DeleteTransactionUseCase(transactions, currentUser).execute(transaction.getId());

        verify(transactions).update(argThat(updated ->
                updated.getId().equals(transaction.getId()) && updated.isDeleted()
        ));
    }

    @Test
    void rejectsDeletionOfOtherUsersTransaction() {
        assertThrows(TransactionNotFoundException.class, () ->
                new DeleteTransactionUseCase(transactions, currentUser).execute(UUID.randomUUID())
        );

        verify(transactions, never()).update(any());
    }

    @Test
    void updatesTransferBetweenOwnedAccounts() {
        Transfer original = existingTransfer();

        when(transfers.findByIdAndUserId(original.getId(), userId))
                .thenReturn(Optional.of(original));

        when(accounts.belongsTo(accountId, userId)).thenReturn(true);
        when(accounts.belongsTo(otherAccountId, userId)).thenReturn(true);
        when(transfers.update(any(Transfer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var command = new UpdateTransferCommand(
                otherAccountId, accountId, new BigDecimal("15.00"), date, "Corrigida"
        );

        var result = new UpdateTransferUseCase(
                transfers, accounts, currentUser
        ).execute(original.getId(), command);

        assertEquals(original.getId(), result.id());
        assertEquals(otherAccountId, result.sourceAccountId());
        assertEquals(accountId, result.destinationAccountId());
        assertEquals(new BigDecimal("15.00"), result.amount());
    }

    @Test
    void rejectsTransferUpdateWithSameAccount() {
        Transfer original = existingTransfer();

        when(transfers.findByIdAndUserId(original.getId(), userId))
                .thenReturn(Optional.of(original));

        assertThrows(IllegalArgumentException.class, () ->
                new UpdateTransferUseCase(
                        transfers, accounts, currentUser
                ).execute(
                        original.getId(),
                        new UpdateTransferCommand(
                                accountId, accountId, BigDecimal.TEN, date, null
                        )
                )
        );

        verify(transfers, never()).update(any());
    }

    @Test
    void cannotUpdateAnotherUsersTransfer() {
        assertThrows(TransferNotFoundException.class, () ->
                new UpdateTransferUseCase(
                        transfers, accounts, currentUser
                ).execute(
                        UUID.randomUUID(),
                        new UpdateTransferCommand(
                                accountId, otherAccountId, BigDecimal.TEN, date, null
                        )
                )
        );

        verify(transfers, never()).update(any());
    }

    @Test
    void logicallyDeletesTransfer() {
        Transfer original = existingTransfer();

        when(transfers.findByIdAndUserId(original.getId(), userId))
                .thenReturn(Optional.of(original));

        new DeleteTransferUseCase(transfers, currentUser).execute(original.getId());

        verify(transfers).update(argThat(transfer ->
                transfer.getId().equals(original.getId()) && transfer.isDeleted()
        ));
    }

    @Test
    void rejectsDeletionOfAnotherUsersTransfer() {
        assertThrows(TransferNotFoundException.class, () ->
                new DeleteTransferUseCase(transfers, currentUser).execute(UUID.randomUUID())
        );

        verify(transfers, never()).update(any());
    }
}
