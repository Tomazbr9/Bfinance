package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.UpdateTransferCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransferResponse;
import com.tomazbr9.bfinance.transactions.application.exception.TransferNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateTransferUseCase {

    private final TransferRepository repository;
    private final AccountLookup accountLookup;
    private final CurrentUserProvider currentUserProvider;

    public UpdateTransferUseCase(
            TransferRepository repository,
            AccountLookup accountLookup,
            CurrentUserProvider currentUserProvider
    ) {
        this.repository = repository;
        this.accountLookup = accountLookup;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public TransferResponse execute(UUID transferId, UpdateTransferCommand command) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Transfer existing = repository.findByIdAndUserId(transferId, userId)
                .orElseThrow(TransferNotFoundException::new);

        Transfer updated = existing.update(
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.amount(),
                command.date(),
                command.description()
        );

        if (!accountLookup.belongsTo(updated.getSourceAccountId(), userId)) {
            throw new IllegalArgumentException("Conta de origem não encontrada para o usuário");
        }

        if (!accountLookup.belongsTo(updated.getDestinationAccountId(), userId)) {
            throw new IllegalArgumentException("Conta de destino não encontrada para o usuário");
        }

        return TransferResponse.from(repository.update(updated));
    }
}
