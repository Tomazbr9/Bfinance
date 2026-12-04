package com.tomazbr9.bfinance.transactions.infrastructure.persistence;

import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import com.tomazbr9.bfinance.transactions.infrastructure.mapper.TransactionMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TransactionJpaRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public FinancialTransaction save(FinancialTransaction transaction) {
        entityManager.persist(TransactionMapper.toJpa(transaction));
        return transaction;
    }

    @Override
    @Transactional
    public FinancialTransaction update(FinancialTransaction transaction) {
        repository.save(TransactionMapper.toJpa(transaction));
        return transaction;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FinancialTransaction> findByIdAndUserId(UUID id, UUID userId) {
        return repository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .map(TransactionMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinancialTransaction> findAllByUserId(UUID userId) {
        return repository.findAllByUserIdAndDeletedFalseOrderByDateDescIdDesc(userId)
                .stream()
                .map(TransactionMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal sumByAccountAndTypeUntil(
            UUID accountId,
            UUID userId,
            TransactionType type,
            LocalDate referenceDate
    ) {
        BigDecimal total = repository.sumByAccountAndTypeUntil(
                accountId, userId, type, referenceDate
        );

        return total == null ? BigDecimal.ZERO : total;
    }
}
