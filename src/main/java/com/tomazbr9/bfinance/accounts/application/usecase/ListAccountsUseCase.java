package com.tomazbr9.bfinance.accounts.application.usecase;

import com.tomazbr9.bfinance.accounts.application.dto.AccountResponse;
import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ListAccountsUseCase {
    private final AccountRepository repository;
    private final CurrentUserProvider currentUserProvider;

    public ListAccountsUseCase(AccountRepository repository, CurrentUserProvider currentUserProvider) {
        this.repository = repository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> execute() {
        return repository.findAllByUserId(currentUserProvider.getCurrentUserId()).stream()
                .map(a -> new AccountResponse(a.getId(), a.getName(), a.getInitialBalance())).toList();
    }
}
