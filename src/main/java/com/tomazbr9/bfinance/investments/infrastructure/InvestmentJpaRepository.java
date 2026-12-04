package com.tomazbr9.bfinance.investments.infrastructure;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvestmentJpaRepository extends JpaRepository<InvestmentJpaEntity, UUID> {

    Optional<InvestmentJpaEntity> findByIdAndUserId(UUID id, UUID userId);

    List<InvestmentJpaEntity> findAllByUserIdOrderByNameAsc(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i FROM InvestmentJpaEntity i
            WHERE i.id = :investmentId AND i.userId = :userId
            """)
    Optional<InvestmentJpaEntity> findOwnedForUpdate(
            @Param("investmentId") UUID investmentId,
            @Param("userId") UUID userId
    );
}
