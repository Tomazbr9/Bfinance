package com.tomazbr9.bfinance.investments.infrastructure;

import com.tomazbr9.bfinance.investments.domain.InvestmentMovement;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementRepository;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class InvestmentMovementRepositoryAdapter implements InvestmentMovementRepository {

    private final InvestmentMovementJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    public InvestmentMovement save(InvestmentMovement movement) {
        entityManager.persist(toJpa(movement));
        return movement;
    }

    @Override
    public List<InvestmentMovement> findAllByInvestment(UUID investmentId, UUID userId) {
        return repository.findAllByInvestmentIdAndUserIdOrderByDateAscIdAsc(investmentId, userId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public BigDecimal sumByInvestmentTypeUntil(
            UUID investmentId, UUID userId, InvestmentMovementType type, LocalDate date
    ) {
        return zeroIfNull(repository.sumByInvestment(investmentId, userId, type, date));
    }

    @Override
    public BigDecimal sumByAccountTypeUntil(
            UUID accountId, UUID userId, InvestmentMovementType type, LocalDate date
    ) {
        return zeroIfNull(repository.sumByAccount(accountId, userId, type, date));
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private InvestmentMovementJpaEntity toJpa(InvestmentMovement movement) {
        return InvestmentMovementJpaEntity.builder()
                .id(movement.id())
                .userId(movement.userId())
                .investmentId(movement.investmentId())
                .accountId(movement.accountId())
                .type(movement.type())
                .amount(movement.amount())
                .date(movement.date())
                .build();
    }

    private InvestmentMovement toDomain(InvestmentMovementJpaEntity entity) {
        return new InvestmentMovement(
                entity.getId(), entity.getUserId(),
                entity.getInvestmentId(), entity.getAccountId(),
                entity.getType(), entity.getAmount(), entity.getDate()
        );
    }
}
