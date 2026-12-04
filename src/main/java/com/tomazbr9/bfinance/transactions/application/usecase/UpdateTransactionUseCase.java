package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.categories.CategoryLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.UpdateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransactionResponse;
import com.tomazbr9.bfinance.transactions.application.exception.TransactionNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateTransactionUseCase {

    private final TransactionRepository repository;
    private final AccountLookup accountLookup;
    private final CategoryLookup categoryLookup;
    private final CurrentUserProvider currentUserProvider;

    public UpdateTransactionUseCase(
            TransactionRepository repository,
            AccountLookup accountLookup,
            CategoryLookup categoryLookup,
            CurrentUserProvider currentUserProvider
    ) {
        this.repository = repository;
        this.accountLookup = accountLookup;
        this.categoryLookup = categoryLookup;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public TransactionResponse execute(UUID transactionId, UpdateTransactionCommand command) {
        UUID userId = currentUserProvider.getCurrentUserId();

        FinancialTransaction existing = repository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(TransactionNotFoundException::new);

        FinancialTransaction updated = existing.update(
                command.accountId(),
                command.categoryId(),
                command.description(),
                command.amount(),
                command.date(),
                command.type()
        );

        if (!accountLookup.belongsTo(updated.getAccountId(), userId)) {
            throw new IllegalArgumentException("Conta não encontrada para o usuário");
        }

        if (!categoryLookup.belongsTo(updated.getCategoryId(), userId)) {
            throw new IllegalArgumentException("Categoria não encontrada para o usuário");
        }

        return TransactionResponse.from(repository.update(updated));
    }
}
