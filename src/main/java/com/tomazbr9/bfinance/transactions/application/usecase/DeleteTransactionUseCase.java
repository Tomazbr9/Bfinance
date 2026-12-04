package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.exception.TransactionNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteTransactionUseCase {

    private final TransactionRepository repository;
    private final CurrentUserProvider currentUserProvider;

    public DeleteTransactionUseCase(
            TransactionRepository repository,
            CurrentUserProvider currentUserProvider
    ) {
        this.repository = repository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public void execute(UUID transactionId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        FinancialTransaction transaction = repository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(TransactionNotFoundException::new);

        repository.update(transaction.markDeleted());
    }
}
