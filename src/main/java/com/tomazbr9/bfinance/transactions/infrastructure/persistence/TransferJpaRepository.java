package com.tomazbr9.bfinance.transactions.infrastructure.persistence;

import com.tomazbr9.bfinance.transactions.infrastructure.entity.TransferJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferJpaRepository extends JpaRepository<TransferJpaEntity, UUID> {

    Optional<TransferJpaEntity> findByIdAndUserIdAndDeletedFalse(UUID id, UUID userId);

    List<TransferJpaEntity> findAllByUserIdAndDeletedFalseOrderByDateDescIdDesc(UUID userId);

    @Query("""
            SELECT SUM(t.amount)
            FROM TransferJpaEntity t
            WHERE t.userId = :userId
              AND t.destinationAccountId = :accountId
              AND t.date <= :referenceDate
              AND t.deleted = false
            """)
    BigDecimal sumIncomingUntil(
            @Param("accountId") UUID accountId,
            @Param("userId") UUID userId,
            @Param("referenceDate") LocalDate referenceDate
    );

    @Query("""
            SELECT SUM(t.amount)
            FROM TransferJpaEntity t
            WHERE t.userId = :userId
              AND t.sourceAccountId = :accountId
              AND t.date <= :referenceDate
              AND t.deleted = false
            """)
    BigDecimal sumOutgoingUntil(
            @Param("accountId") UUID accountId,
            @Param("userId") UUID userId,
            @Param("referenceDate") LocalDate referenceDate
    );
}
