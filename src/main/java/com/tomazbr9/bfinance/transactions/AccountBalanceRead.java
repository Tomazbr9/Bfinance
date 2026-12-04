package com.tomazbr9.bfinance.transactions;

import com.tomazbr9.bfinance.transactions.application.usecase.GetAccountBalanceUseCase;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Public balance contract; consumers need not import transaction application internals.
 */
@Service
public class AccountBalanceRead {

    private final GetAccountBalanceUseCase useCase;

    public AccountBalanceRead(GetAccountBalanceUseCase useCase) {
        this.useCase = useCase;
    }

    public BigDecimal balanceOf(UUID accountId, LocalDate referenceDate) {
        return useCase.execute(accountId, referenceDate).balance();
    }
}
