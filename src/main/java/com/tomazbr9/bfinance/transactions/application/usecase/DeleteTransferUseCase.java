package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.exception.TransferNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteTransferUseCase {

    private final TransferRepository repository;
    private final CurrentUserProvider currentUserProvider;

    public DeleteTransferUseCase(
            TransferRepository repository,
            CurrentUserProvider currentUserProvider
    ) {
        this.repository = repository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public void execute(UUID transferId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Transfer transfer = repository.findByIdAndUserId(transferId, userId)
                .orElseThrow(TransferNotFoundException::new);

        repository.update(transfer.markDeleted());
    }
}
