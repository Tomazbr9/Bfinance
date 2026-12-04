package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.dto.AccountBalanceResponse;
import com.tomazbr9.bfinance.transactions.application.exception.AccountBalanceAccountNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class GetAccountBalanceUseCase {

    private final AccountLookup accountLookup;
    private final TransactionRepository transactionRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetAccountBalanceUseCase(
            AccountLookup accountLookup,
            TransactionRepository transactionRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.accountLookup = accountLookup;
        this.transactionRepository = transactionRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public AccountBalanceResponse execute(UUID accountId, LocalDate referenceDate) {
        if (accountId == null || referenceDate == null) {
            throw new IllegalArgumentException("Conta e data de referência são obrigatórias");
        }

        UUID userId = currentUserProvider.getCurrentUserId();

        BigDecimal initialBalance = accountLookup.initialBalanceOf(accountId, userId)
                .orElseThrow(AccountBalanceAccountNotFoundException::new);

        BigDecimal income = transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.INCOME, referenceDate
        );

        BigDecimal expense = transactionRepository.sumByAccountAndTypeUntil(
                accountId, userId, TransactionType.EXPENSE, referenceDate
        );

        BigDecimal balance = initialBalance.add(income).subtract(expense);

        return new AccountBalanceResponse(
                accountId,
                referenceDate,
                initialBalance,
                income,
                expense,
                balance
        );
    }
}
