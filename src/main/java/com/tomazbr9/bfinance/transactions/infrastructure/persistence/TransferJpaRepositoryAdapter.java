package com.tomazbr9.bfinance.transactions.infrastructure.persistence;

import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import com.tomazbr9.bfinance.transactions.infrastructure.mapper.TransferMapper;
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
public class TransferJpaRepositoryAdapter implements TransferRepository {

    private final TransferJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public Transfer save(Transfer transfer) {
        entityManager.persist(TransferMapper.toJpa(transfer));
        return transfer;
    }

    @Override
    @Transactional
    public Transfer update(Transfer transfer) {
        repository.save(TransferMapper.toJpa(transfer));
        return transfer;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transfer> findByIdAndUserId(UUID transferId, UUID userId) {
        return repository.findByIdAndUserIdAndDeletedFalse(transferId, userId)
                .map(TransferMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transfer> findAllByUserId(UUID userId) {
        return repository.findAllByUserIdAndDeletedFalseOrderByDateDescIdDesc(userId)
                .stream()
                .map(TransferMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal sumIncomingUntil(UUID accountId, UUID userId, LocalDate referenceDate) {
        BigDecimal total = repository.sumIncomingUntil(accountId, userId, referenceDate);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal sumOutgoingUntil(UUID accountId, UUID userId, LocalDate referenceDate) {
        BigDecimal total = repository.sumOutgoingUntil(accountId, userId, referenceDate);
        return total == null ? BigDecimal.ZERO : total;
    }
}
