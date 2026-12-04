package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.investments.InvestmentAccountFlow;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.exception.AccountBalanceAccountNotFoundException;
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
import static org.mockito.Mockito.*;

class GetAccountBalanceUseCaseTest {

    private final AccountLookup accountLookup = mock(AccountLookup.class);
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final TransferRepository transferRepository = mock(TransferRepository.class);
    private final InvestmentAccountFlow investmentAccountFlow = mock(InvestmentAccountFlow.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private final GetAccountBalanceUseCase useCase = new GetAccountBalanceUseCase(
            accountLookup,
            transactionRepository,
            transferRepository,
            investmentAccountFlow,
            currentUserProvider
    );

    private final UUID userId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);

        when(transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.INCOME, date
        )).thenReturn(BigDecimal.ZERO);

        when(transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.EXPENSE, date
        )).thenReturn(BigDecimal.ZERO);

        when(transferRepository.sumIncomingUntil(accountId, userId, date))
                .thenReturn(BigDecimal.ZERO);

        when(transferRepository.sumOutgoingUntil(accountId, userId, date))
                .thenReturn(BigDecimal.ZERO);

        when(investmentAccountFlow.applicationsUntil(accountId, userId, date))
                .thenReturn(BigDecimal.ZERO);

        when(investmentAccountFlow.redemptionsUntil(accountId, userId, date))
                .thenReturn(BigDecimal.ZERO);
    }

    @Test
    void calculatesBalanceWithIncomeExpenseAndTransfers() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(new BigDecimal("100.00")));

        when(transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.INCOME, date
        )).thenReturn(new BigDecimal("250.00"));

        when(transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.EXPENSE, date
        )).thenReturn(new BigDecimal("70.00"));

        when(transferRepository.sumIncomingUntil(accountId, userId, date))
                .thenReturn(new BigDecimal("30.00"));

        when(transferRepository.sumOutgoingUntil(accountId, userId, date))
                .thenReturn(new BigDecimal("20.00"));

        var result = useCase.execute(accountId, date);

        assertEquals(new BigDecimal("100.00"), result.initialBalance());
        assertEquals(new BigDecimal("250.00"), result.totalIncome());
        assertEquals(new BigDecimal("70.00"), result.totalExpense());
        assertEquals(new BigDecimal("30.00"), result.totalIncomingTransfers());
        assertEquals(new BigDecimal("20.00"), result.totalOutgoingTransfers());
        assertEquals(new BigDecimal("290.00"), result.balance());
        assertEquals(date, result.referenceDate());
    }

    @Test
    void allowsNegativeBalance() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(BigDecimal.ZERO));

        when(transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.EXPENSE, date
        )).thenReturn(new BigDecimal("80.00"));

        assertEquals(new BigDecimal("-80.00"), useCase.execute(accountId, date).balance());
    }

    @Test
    void doesNotRevealOtherUsersAccount() {
        when(accountLookup.initialBalanceOf(accountId, userId)).thenReturn(Optional.empty());

        assertThrows(AccountBalanceAccountNotFoundException.class, () ->
                useCase.execute(accountId, date)
        );

        verifyNoInteractions(transferRepository, investmentAccountFlow);
    }

    @Test
    void rejectsMissingReferenceDate() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(accountId, null));
        verifyNoInteractions(transferRepository);
    }

    @Test
    void returnsInitialBalanceWhenThereAreNoMovements() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(new BigDecimal("50.00")));

        var result = useCase.execute(accountId, date);

        assertEquals(new BigDecimal("50.00"), result.balance());
        assertEquals(BigDecimal.ZERO, result.totalIncomingTransfers());
        assertEquals(BigDecimal.ZERO, result.totalOutgoingTransfers());
    }
    @Test
    void includesApplicationsAndRedemptionsInAccountBalance() {
        when(accountLookup.initialBalanceOf(accountId, userId))
                .thenReturn(Optional.of(new BigDecimal("1000.00")));

        when(investmentAccountFlow.applicationsUntil(accountId, userId, date))
                .thenReturn(new BigDecimal("300.00"));

        when(investmentAccountFlow.redemptionsUntil(accountId, userId, date))
                .thenReturn(new BigDecimal("50.00"));

        var result = useCase.execute(accountId, date);

        assertEquals(new BigDecimal("300.00"), result.totalApplications());
        assertEquals(new BigDecimal("50.00"), result.totalRedemptions());
        assertEquals(new BigDecimal("750.00"), result.balance());
    }
}
