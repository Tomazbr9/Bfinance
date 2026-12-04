package com.tomazbr9.bfinance.investments;

import com.tomazbr9.bfinance.investments.domain.Investment;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovement;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementRepository;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import com.tomazbr9.bfinance.investments.domain.InvestmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Public read-only dashboard facade for the investments module.
 */
@Service
public class InvestmentDashboardRead {

    private final InvestmentRepository investments;
    private final InvestmentMovementRepository movements;

    public InvestmentDashboardRead(
            InvestmentRepository investments,
            InvestmentMovementRepository movements
    ) {
        this.investments = investments;
        this.movements = movements;
    }

    @Transactional(readOnly = true)
    public BigDecimal totalInvested(UUID userId, LocalDate referenceDate) {
        BigDecimal total = BigDecimal.ZERO;

        for (Investment investment : investments.findAllByUserId(userId)) {
            BigDecimal applied = movements.sumByInvestmentTypeUntil(
                    investment.id(),
                    userId,
                    InvestmentMovementType.APPLICATION,
                    referenceDate
            );

            BigDecimal redeemed = movements.sumByInvestmentTypeUntil(
                    investment.id(),
                    userId,
                    InvestmentMovementType.REDEMPTION,
                    referenceDate
            );

            total = total.add(investment.initialAmount()).add(applied).subtract(redeemed);
        }

        return total;
    }

    @Transactional(readOnly = true)
    public List<Movement> recent(UUID userId, LocalDate referenceDate, int limit) {
        List<Movement> result = new ArrayList<>();

        for (Investment investment : investments.findAllByUserId(userId)) {
            for (InvestmentMovement movement :
                    movements.findAllByInvestment(investment.id(), userId)) {
                if (!movement.date().isAfter(referenceDate)) {
                    result.add(new Movement(
                            movement.id(),
                            movement.investmentId(),
                            movement.accountId(),
                            investment.name(),
                            movement.type().name(),
                            movement.date(),
                            movement.amount()
                    ));
                }
            }
        }

        return result.stream()
                .sorted(Comparator.comparing(Movement::date).reversed()
                        .thenComparing(Movement::id))
                .limit(limit)
                .toList();
    }

    public record Movement(
            UUID id,
            UUID investmentId,
            UUID accountId,
            String investmentName,
            String type,
            LocalDate date,
            BigDecimal amount
    ) {
    }
}
