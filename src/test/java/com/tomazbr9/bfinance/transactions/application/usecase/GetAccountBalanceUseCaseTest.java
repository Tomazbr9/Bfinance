package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.exception.AccountBalanceAccountNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GetAccountBalanceUseCaseTest {

    private final AccountLookup accountLookup = mock(AccountLookup.class);
    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final GetAccountBalanceUseCase useCase =
            new GetAccountBalanceUseCase(accountLookup, repository, currentUserProvider);

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
    }

    @Test
    void calculatesBalanceIncludingIncomeAndExpenseUntilReferenceDate() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(new BigDecimal("100.00")));

        when(repository.sumByAccountAndTypeUntil(accountId, userId, TransactionType.INCOME, date))
                .thenReturn(new BigDecimal("250.00"));

        when(repository.sumByAccountAndTypeUntil(accountId, userId, TransactionType.EXPENSE, date))
                .thenReturn(new BigDecimal("70.00"));

        var result = useCase.execute(accountId, date);

        assertEquals(new BigDecimal("100.00"), result.initialBalance());
        assertEquals(new BigDecimal("250.00"), result.totalIncome());
        assertEquals(new BigDecimal("70.00"), result.totalExpense());
        assertEquals(new BigDecimal("280.00"), result.balance());
        assertEquals(date, result.referenceDate());
    }

    @Test
    void allowsNegativeBalance() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(BigDecimal.ZERO));

        when(repository.sumByAccountAndTypeUntil(accountId, userId, TransactionType.INCOME, date))
                .thenReturn(BigDecimal.ZERO);

        when(repository.sumByAccountAndTypeUntil(accountId, userId, TransactionType.EXPENSE, date))
                .thenReturn(new BigDecimal("80.00"));

        assertEquals(new BigDecimal("-80.00"), useCase.execute(accountId, date).balance());
    }

    @Test
    void doesNotRevealOtherUsersAccount() {
        when(accountLookup.initialBalanceOf(accountId, userId)).thenReturn(Optional.empty());

        assertThrows(AccountBalanceAccountNotFoundException.class, () -> useCase.execute(accountId, date));

        verifyNoInteractions(repository);
    }

    @Test
    void rejectsMissingReferenceDate() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(accountId, null));
        verifyNoInteractions(repository);
    }

    @Test
    void includesNoMovementsAsZeroTotals() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(new BigDecimal("50.00")));

        when(repository.sumByAccountAndTypeUntil(accountId, userId, TransactionType.INCOME, date))
                .thenReturn(BigDecimal.ZERO);

        when(repository.sumByAccountAndTypeUntil(accountId, userId, TransactionType.EXPENSE, date))
                .thenReturn(BigDecimal.ZERO);

        assertEquals(new BigDecimal("50.00"), useCase.execute(accountId, date).balance());
    }
}
