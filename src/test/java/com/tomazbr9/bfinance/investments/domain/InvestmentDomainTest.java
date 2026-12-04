package com.tomazbr9.bfinance.investments.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InvestmentDomainTest {

    private final UUID userId = UUID.randomUUID();

    @Test
    void normalizesNameAndInitialAmount() {
        Investment investment = Investment.create(
                userId, "  Tesouro Direto  ", new BigDecimal("150.5")
        );

        assertEquals("Tesouro Direto", investment.name());
        assertEquals(new BigDecimal("150.50"), investment.initialAmount());
    }

    @Test
    void rejectsNegativeInitialAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                Investment.create(userId, "CDB", new BigDecimal("-1.00"))
        );
    }

    @Test
    void rejectsFractionalCent() {
        assertThrows(IllegalArgumentException.class, () ->
                Investment.create(userId, "CDB", new BigDecimal("1.001"))
        );
    }

    @Test
    void requiresPositiveMovementValue() {
        assertThrows(IllegalArgumentException.class, () ->
                InvestmentMovement.create(
                        userId,
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        InvestmentMovementType.APPLICATION,
                        BigDecimal.ZERO,
                        LocalDate.now()
                )
        );
    }

    @Test
    void allowsFutureInvestmentMovements() {
        LocalDate future = LocalDate.of(2028, 1, 10);

        InvestmentMovement movement = InvestmentMovement.create(
                userId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                InvestmentMovementType.REDEMPTION,
                BigDecimal.ONE,
                future
        );

        assertEquals(future, movement.date());
    }
}
