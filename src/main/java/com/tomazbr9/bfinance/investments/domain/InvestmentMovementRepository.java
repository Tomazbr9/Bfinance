package com.tomazbr9.bfinance.investments.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface InvestmentMovementRepository {

    InvestmentMovement save(InvestmentMovement movement);

    List<InvestmentMovement> findAllByInvestment(UUID investmentId, UUID userId);

    BigDecimal sumByInvestmentTypeUntil(
            UUID investmentId, UUID userId,
            InvestmentMovementType type, LocalDate date
    );

    BigDecimal sumByAccountTypeUntil(
            UUID accountId, UUID userId,
            InvestmentMovementType type, LocalDate date
    );
}
