package com.tomazbr9.bfinance.dashboard.application;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.investments.InvestmentDashboardRead;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.AccountBalanceRead;
import com.tomazbr9.bfinance.transactions.TransactionDashboardRead;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GetDashboardUseCaseTest {

    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final AccountLookup accountLookup = mock(AccountLookup.class);
    private final AccountBalanceRead accountBalanceRead = mock(AccountBalanceRead.class);
    private final TransactionDashboardRead transactionRead = mock(TransactionDashboardRead.class);
    private final InvestmentDashboardRead investmentRead = mock(InvestmentDashboardRead.class);

    private final GetDashboardUseCase useCase = new GetDashboardUseCase(
            currentUserProvider, accountLookup, accountBalanceRead,
            transactionRead, investmentRead
    );

    private final UUID userId = UUID.randomUUID();
    private final UUID checking = UUID.randomUUID();
    private final UUID savings = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);

        when(accountLookup.listOwned(userId)).thenReturn(List.of(
                new AccountLookup.AccountSummary(checking, "Inter"),
                new AccountLookup.AccountSummary(savings, "Nubank")
        ));

        when(accountBalanceRead.balanceOf(checking, date))
                .thenReturn(new BigDecimal("500.00"));

        when(accountBalanceRead.balanceOf(savings, date))
                .thenReturn(new BigDecimal("-100.00"));

        when(transactionRead.monthlyTotals(userId, date))
                .thenReturn(new TransactionDashboardRead.MonthlyTotals(
                        new BigDecimal("1200.00"), new BigDecimal("300.00")
                ));

        when(transactionRead.recent(userId, date, 10)).thenReturn(List.of());
        when(investmentRead.recent(userId, date, 10)).thenReturn(List.of());

        when(investmentRead.totalInvested(userId, date))
                .thenReturn(new BigDecimal("2000.00"));
    }

    @Test
    void calculatesTotalBalancesAndMonthlyResult() {
        DashboardResponse result = useCase.execute(date);

        assertEquals(new BigDecimal("400.00"), result.accountsBalance());
        assertEquals(new BigDecimal("1200.00"), result.monthlyIncome());
        assertEquals(new BigDecimal("300.00"), result.monthlyExpense());
        assertEquals(new BigDecimal("900.00"), result.monthlyResult());
        assertEquals(new BigDecimal("2000.00"), result.investedBalance());
        assertEquals(new BigDecimal("2400.00"), result.totalPatrimony());
        assertEquals(LocalDate.of(2026, 12, 1), result.monthStart());
        assertEquals(2, result.accounts().size());
    }

    @Test
    void mergesRecentMovementsAcrossModulesAndExcludesFutureData() {
        UUID transactionId = UUID.randomUUID();
        UUID investmentMovementId = UUID.randomUUID();

        when(transactionRead.recent(userId, date, 10)).thenReturn(List.of(
                new TransactionDashboardRead.Movement(
                        transactionId, "TRANSACTION", "EXPENSE",
                        date.minusDays(2), BigDecimal.TEN, "Mercado", checking, null
                )
        ));

        when(investmentRead.recent(userId, date, 10)).thenReturn(List.of(
                new InvestmentDashboardRead.Movement(
                        investmentMovementId, UUID.randomUUID(),
                        savings, "Tesouro", "APPLICATION",
                        date, new BigDecimal("50.00")
                )
        ));

        var recent = useCase.execute(date).recentMovements();

        assertEquals(2, recent.size());
        assertEquals(investmentMovementId, recent.getFirst().id());
        assertEquals("INVESTMENT", recent.getFirst().source());
        assertEquals(transactionId, recent.get(1).id());
    }

    @Test
    void rejectsNullReferenceDateBeforeAccessingRepositories() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(null));
        verifyNoInteractions(accountBalanceRead);
    }
}
