package com.tomazbr9.bfinance.accounts.domain.repository;

import com.tomazbr9.bfinance.accounts.domain.entity.Account;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {
    Optional<Account> findByIdAndUserId(UUID id, UUID userId);
    List<Account> findAllByUserId(UUID userId);
    Account save(Account account);
    int deleteByIdAndUserId(UUID id, UUID userId);
}
