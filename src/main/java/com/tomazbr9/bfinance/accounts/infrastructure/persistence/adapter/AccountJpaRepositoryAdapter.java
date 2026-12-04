package com.tomazbr9.bfinance.accounts.infrastructure.persistence.adapter;

import com.tomazbr9.bfinance.accounts.domain.entity.Account;
import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import com.tomazbr9.bfinance.accounts.infrastructure.entity.AccountJpaEntity;
import com.tomazbr9.bfinance.accounts.infrastructure.mapper.AccountMapper;
import com.tomazbr9.bfinance.accounts.infrastructure.persistence.repository.AccountJpaRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AccountJpaRepositoryAdapter implements AccountRepository {
    private final AccountJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findByIdAndUserId(UUID id, UUID userId) {
        return repository.findByIdAndUserId(id, userId).map(AccountMapper::toEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findAllByUserId(UUID userId) {
        return repository.findAllByUserIdOrderByNameAsc(userId).stream()
                .map(AccountMapper::toEntity).toList();
    }

    @Override
    @Transactional
    public Account save(Account account) {
        AccountJpaEntity jpaEntity = AccountMapper.toJpaEntity(account);
        if (!repository.existsById(jpaEntity.getId())) {
            entityManager.persist(jpaEntity);
            return account;
        }
        return AccountMapper.toEntity(repository.save(jpaEntity));
    }

    @Override
    @Transactional
    public int deleteByIdAndUserId(UUID id, UUID userId) {
        return repository.deleteByIdAndUserId(id, userId);
    }
}
