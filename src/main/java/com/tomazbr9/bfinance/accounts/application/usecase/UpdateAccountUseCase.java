package com.tomazbr9.bfinance.accounts.application.usecase;

import com.tomazbr9.bfinance.accounts.application.command.UpdateAccountCommand;
import com.tomazbr9.bfinance.accounts.application.dto.AccountResponse;
import com.tomazbr9.bfinance.accounts.application.exception.AccountNotFoundException;
import com.tomazbr9.bfinance.accounts.domain.entity.Account;
import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class UpdateAccountUseCase {
    private final AccountRepository repository;
    private final CurrentUserProvider currentUserProvider;

    public UpdateAccountUseCase(AccountRepository repository, CurrentUserProvider currentUserProvider) {
        this.repository = repository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public AccountResponse execute(UUID id, UpdateAccountCommand command) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Account account = repository.findByIdAndUserId(id, userId)
                .orElseThrow(AccountNotFoundException::new);
        account.update(command.name(), command.initialBalance());
        Account saved = repository.save(account);
        return new AccountResponse(saved.getId(), saved.getName(), saved.getInitialBalance());
    }
}
