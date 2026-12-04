package com.tomazbr9.bfinance.transactions.infrastructure.persistence;

import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.infrastructure.entity.TransactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<TransactionJpaEntity, UUID> {

    Optional<TransactionJpaEntity> findByIdAndUserIdAndDeletedFalse(UUID id, UUID userId);

    List<TransactionJpaEntity> findAllByUserIdAndDeletedFalseOrderByDateDescIdDesc(UUID userId);

    @Query("""
            SELECT SUM(t.amount)
            FROM TransactionJpaEntity t
            WHERE t.userId = :userId
              AND t.accountId = :accountId
              AND t.type = :type
              AND t.date <= :referenceDate
              AND t.deleted = false
            """)
    BigDecimal sumByAccountAndTypeUntil(
            @Param("accountId") UUID accountId,
            @Param("userId") UUID userId,
            @Param("type") TransactionType type,
            @Param("referenceDate") LocalDate referenceDate
    );
}
