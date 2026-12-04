package com.tomazbr9.bfinance.accounts;
import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;
import java.util.UUID;
@Service
public class AccountLookup {
    private final AccountRepository repository;
    public AccountLookup(AccountRepository repository) {
        this.repository = repository;
    }

    public boolean belongsTo(UUID accountId, UUID userId) {
        return repository.findByIdAndUserId(accountId, userId).isPresent();
    }
}
