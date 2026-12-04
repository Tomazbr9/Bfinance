package com.tomazbr9.bfinance.accounts;

import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public read-only contract for other business modules.
 */
@Service
public class AccountLookup {

    private final AccountRepository repository;

    public AccountLookup(AccountRepository repository) {
        this.repository = repository;
    }

    public boolean belongsTo(UUID accountId, UUID userId) {
        return repository.findByIdAndUserId(accountId, userId).isPresent();
    }

    public Optional<BigDecimal> initialBalanceOf(UUID accountId, UUID userId) {
        return repository.findByIdAndUserId(accountId, userId)
                .map(account -> account.getInitialBalance());
    }

    public List<AccountSummary> listOwned(UUID userId) {
        return repository.findAllByUserId(userId)
                .stream()
                .map(account -> new AccountSummary(account.getId(), account.getName()))
                .toList();
    }

    public record AccountSummary(UUID id, String name) {
    }
}
