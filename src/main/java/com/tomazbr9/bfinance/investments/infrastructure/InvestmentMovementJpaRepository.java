package com.tomazbr9.bfinance.investments.infrastructure;

import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface InvestmentMovementJpaRepository
        extends JpaRepository<InvestmentMovementJpaEntity, UUID> {

    List<InvestmentMovementJpaEntity> findAllByInvestmentIdAndUserIdOrderByDateAscIdAsc(
            UUID investmentId, UUID userId
    );

    @Query("""
            SELECT SUM(m.amount) FROM InvestmentMovementJpaEntity m
            WHERE m.investmentId = :investmentId AND m.userId = :userId
              AND m.type = :type AND m.date <= :date
            """)
    BigDecimal sumByInvestment(
            @Param("investmentId") UUID investmentId,
            @Param("userId") UUID userId,
            @Param("type") InvestmentMovementType type,
            @Param("date") LocalDate date
    );

    @Query("""
            SELECT SUM(m.amount) FROM InvestmentMovementJpaEntity m
            WHERE m.accountId = :accountId AND m.userId = :userId
              AND m.type = :type AND m.date <= :date
            """)
    BigDecimal sumByAccount(
            @Param("accountId") UUID accountId,
            @Param("userId") UUID userId,
            @Param("type") InvestmentMovementType type,
            @Param("date") LocalDate date
    );
}
