package com.tomazbr9.bfinance.transactions.infrastructure.persistence;
import com.tomazbr9.bfinance.transactions.infrastructure.entity.TransactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface TransactionJpaRepository extends JpaRepository<TransactionJpaEntity, UUID> {
    Optional<TransactionJpaEntity> findByIdAndUserId(UUID id, UUID userId);
    List<TransactionJpaEntity> findAllByUserIdOrderByDateDescIdDesc(UUID userId);
}
