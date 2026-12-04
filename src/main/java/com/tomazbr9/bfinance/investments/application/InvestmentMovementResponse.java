package com.tomazbr9.bfinance.investments.application;

import com.tomazbr9.bfinance.investments.domain.InvestmentMovement;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvestmentMovementResponse(
        UUID id,
        UUID investmentId,
        UUID accountId,
        InvestmentMovementType type,
        BigDecimal amount,
        LocalDate date
) {

    public static InvestmentMovementResponse from(InvestmentMovement movement) {
        return new InvestmentMovementResponse(
                movement.id(),
                movement.investmentId(),
                movement.accountId(),
                movement.type(),
                movement.amount(),
                movement.date()
        );
    }
}
