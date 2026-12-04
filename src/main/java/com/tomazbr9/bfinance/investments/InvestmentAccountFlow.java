package com.tomazbr9.bfinance.investments;

import com.tomazbr9.bfinance.investments.domain.InvestmentMovementRepository;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Public contract used by the transactions module to calculate account balances.
 * Investment internals remain encapsulated inside the investments module.
 */
@Service
public class InvestmentAccountFlow {

    private final InvestmentMovementRepository repository;

    public InvestmentAccountFlow(InvestmentMovementRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public BigDecimal applicationsUntil(UUID accountId, UUID userId, LocalDate date) {
        return repository.sumByAccountTypeUntil(
                accountId, userId, InvestmentMovementType.APPLICATION, date
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal redemptionsUntil(UUID accountId, UUID userId, LocalDate date) {
        return repository.sumByAccountTypeUntil(
                accountId, userId, InvestmentMovementType.REDEMPTION, date
        );
    }
}
