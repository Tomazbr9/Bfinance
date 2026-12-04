package com.tomazbr9.bfinance.investments;

import com.tomazbr9.bfinance.investments.domain.Investment;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovement;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementRepository;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import com.tomazbr9.bfinance.investments.domain.InvestmentRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvestmentDashboardReadTest {

    private final InvestmentRepository investments = mock(InvestmentRepository.class);
    private final InvestmentMovementRepository movements = mock(InvestmentMovementRepository.class);
    private final InvestmentDashboardRead read = new InvestmentDashboardRead(
            investments, movements
    );

    private final UUID userId = UUID.randomUUID();
    private final UUID investmentId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    @Test
    void includesInitialInvestmentAndEffectiveMovementsOnly() {
        when(investments.findAllByUserId(userId)).thenReturn(List.of(
                new Investment(investmentId, userId, "CDB", new BigDecimal("500.00"))
        ));

        when(movements.sumByInvestmentTypeUntil(
                investmentId, userId, InvestmentMovementType.APPLICATION, date
        )).thenReturn(new BigDecimal("200.00"));

        when(movements.sumByInvestmentTypeUntil(
                investmentId, userId, InvestmentMovementType.REDEMPTION, date
        )).thenReturn(new BigDecimal("50.00"));

        assertEquals(
                new BigDecimal("650.00"),
                read.totalInvested(userId, date)
        );
    }

    @Test
    void excludesFutureMovementsFromRecentHistory() {
        when(investments.findAllByUserId(userId)).thenReturn(List.of(
                new Investment(investmentId, userId, "CDB", BigDecimal.ZERO)
        ));

        when(movements.findAllByInvestment(investmentId, userId)).thenReturn(List.of(
                movement(InvestmentMovementType.APPLICATION, date.minusDays(1)),
                movement(InvestmentMovementType.REDEMPTION, date.plusDays(1))
        ));

        var recent = read.recent(userId, date, 10);

        assertEquals(1, recent.size());
        assertEquals("APPLICATION", recent.getFirst().type());
        assertEquals("CDB", recent.getFirst().investmentName());
    }

    private InvestmentMovement movement(InvestmentMovementType type, LocalDate movementDate) {
        return InvestmentMovement.create(
                userId, investmentId, UUID.randomUUID(),
                type, BigDecimal.TEN, movementDate
        );
    }
}
