package com.tomazbr9.bfinance.investments.infrastructure;

import com.tomazbr9.bfinance.investments.domain.Investment;
import com.tomazbr9.bfinance.investments.domain.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class InvestmentRepositoryAdapter implements InvestmentRepository {

    private final InvestmentJpaRepository repository;

    @Override
    public Investment save(Investment investment) {
        repository.save(toJpa(investment));
        return investment;
    }

    @Override
    public Optional<Investment> findByIdAndUserIdForUpdate(UUID investmentId, UUID userId) {
        return repository.findOwnedForUpdate(investmentId, userId).map(this::toDomain);
    }

    @Override
    public Optional<Investment> findByIdAndUserId(UUID investmentId, UUID userId) {
        return repository.findByIdAndUserId(investmentId, userId).map(this::toDomain);
    }

    @Override
    public List<Investment> findAllByUserId(UUID userId) {
        return repository.findAllByUserIdOrderByNameAsc(userId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private InvestmentJpaEntity toJpa(Investment investment) {
        return InvestmentJpaEntity.builder()
                .id(investment.id())
                .userId(investment.userId())
                .name(investment.name())
                .initialAmount(investment.initialAmount())
                .build();
    }

    private Investment toDomain(InvestmentJpaEntity entity) {
        return new Investment(
                entity.getId(), entity.getUserId(),
                entity.getName(), entity.getInitialAmount()
        );
    }
}
