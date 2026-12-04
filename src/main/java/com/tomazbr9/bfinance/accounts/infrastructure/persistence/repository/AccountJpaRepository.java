package com.tomazbr9.bfinance.accounts.infrastructure.persistence.repository;

import com.tomazbr9.bfinance.accounts.infrastructure.entity.AccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountJpaRepository extends JpaRepository<AccountJpaEntity, UUID> {
    Optional<AccountJpaEntity> findByIdAndUserId(UUID id, UUID userId);
    List<AccountJpaEntity> findAllByUserIdOrderByNameAsc(UUID userId);

    @Modifying
    @Query("DELETE FROM AccountJpaEntity a WHERE a.id = :id AND a.userId = :userId")
    int deleteByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);
}
