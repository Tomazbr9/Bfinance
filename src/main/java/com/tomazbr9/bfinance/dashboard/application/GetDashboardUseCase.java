package com.tomazbr9.bfinance.dashboard.application;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.investments.InvestmentDashboardRead;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.AccountBalanceRead;
import com.tomazbr9.bfinance.transactions.TransactionDashboardRead;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GetDashboardUseCase {

    private static final int RECENT_MOVEMENTS_LIMIT = 10;

    private final CurrentUserProvider currentUserProvider;
    private final AccountLookup accountLookup;
    private final AccountBalanceRead accountBalanceRead;
    private final TransactionDashboardRead transactionDashboardRead;
    private final InvestmentDashboardRead investmentDashboardRead;

    public GetDashboardUseCase(
            CurrentUserProvider currentUserProvider,
            AccountLookup accountLookup,
            AccountBalanceRead accountBalanceRead,
            TransactionDashboardRead transactionDashboardRead,
            InvestmentDashboardRead investmentDashboardRead
    ) {
        this.currentUserProvider = currentUserProvider;
        this.accountLookup = accountLookup;
        this.accountBalanceRead = accountBalanceRead;
        this.transactionDashboardRead = transactionDashboardRead;
        this.investmentDashboardRead = investmentDashboardRead;
    }

    @Transactional(readOnly = true)
    public DashboardResponse execute(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("Data de referência obrigatória");
        }

        UUID userId = currentUserProvider.getCurrentUserId();
        BigDecimal accountsBalance = BigDecimal.ZERO;
        List<DashboardResponse.AccountBalance> accounts = new ArrayList<>();

        for (AccountLookup.AccountSummary account : accountLookup.listOwned(userId)) {
            BigDecimal balance = accountBalanceRead.balanceOf(account.id(), referenceDate);

            accounts.add(new DashboardResponse.AccountBalance(
                    account.id(), account.name(), balance
            ));

            accountsBalance = accountsBalance.add(balance);
        }

        TransactionDashboardRead.MonthlyTotals monthly =
                transactionDashboardRead.monthlyTotals(userId, referenceDate);

        BigDecimal investedBalance =
                investmentDashboardRead.totalInvested(userId, referenceDate);

        BigDecimal monthlyResult = monthly.income().subtract(monthly.expense());

        return new DashboardResponse(
                referenceDate,
                referenceDate.withDayOfMonth(1),
                accountsBalance,
                monthly.income(),
                monthly.expense(),
                monthlyResult,
                investedBalance,
                accountsBalance.add(investedBalance),
                List.copyOf(accounts),
                recentMovements(userId, referenceDate)
        );
    }

    private List<DashboardResponse.RecentMovement> recentMovements(
            UUID userId,
            LocalDate referenceDate
    ) {
        List<DashboardResponse.RecentMovement> movements = new ArrayList<>();

        for (TransactionDashboardRead.Movement movement :
                transactionDashboardRead.recent(userId, referenceDate, RECENT_MOVEMENTS_LIMIT)) {
            movements.add(new DashboardResponse.RecentMovement(
                    movement.id(),
                    movement.source(),
                    movement.type(),
                    movement.date(),
                    movement.amount(),
                    movement.description(),
                    movement.accountId(),
                    movement.destinationAccountId(),
                    null
            ));
        }

        for (InvestmentDashboardRead.Movement movement :
                investmentDashboardRead.recent(userId, referenceDate, RECENT_MOVEMENTS_LIMIT)) {
            movements.add(new DashboardResponse.RecentMovement(
                    movement.id(),
                    "INVESTMENT",
                    movement.type(),
                    movement.date(),
                    movement.amount(),
                    movement.investmentName(),
                    movement.accountId(),
                    null,
                    movement.investmentId()
            ));
        }

        return movements.stream()
                .sorted(Comparator.comparing(DashboardResponse.RecentMovement::date)
                        .reversed()
                        .thenComparing(DashboardResponse.RecentMovement::id))
                .limit(RECENT_MOVEMENTS_LIMIT)
                .toList();
    }
}
