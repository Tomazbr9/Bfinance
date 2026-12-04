package com.tomazbr9.bfinance.investments.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvestmentMovement(
        UUID id,
        UUID userId,
        UUID investmentId,
        UUID accountId,
        InvestmentMovementType type,
        BigDecimal amount,
        LocalDate date
) {

    public InvestmentMovement {
        if (id == null || userId == null || investmentId == null
                || accountId == null || type == null || date == null) {
            throw new IllegalArgumentException("Dados obrigatórios da movimentação não informados");
        }

        amount = Money.validate(amount, true);
    }

    public static InvestmentMovement create(
            UUID userId,
            UUID investmentId,
            UUID accountId,
            InvestmentMovementType type,
            BigDecimal amount,
            LocalDate date
    ) {
        return new InvestmentMovement(
                UUID.randomUUID(), userId, investmentId, accountId, type, amount, date
        );
    }
}
