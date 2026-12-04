package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.CreateTransferCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransferResponse;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateTransferUseCase {

    private final TransferRepository transferRepository;
    private final AccountLookup accountLookup;
    private final CurrentUserProvider currentUserProvider;

    public CreateTransferUseCase(
            TransferRepository transferRepository,
            AccountLookup accountLookup,
            CurrentUserProvider currentUserProvider
    ) {
        this.transferRepository = transferRepository;
        this.accountLookup = accountLookup;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public TransferResponse execute(CreateTransferCommand command) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Transfer transfer = Transfer.create(
                userId,
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.amount(),
                command.date(),
                command.description()
        );

        if (!accountLookup.belongsTo(transfer.getSourceAccountId(), userId)) {
            throw new IllegalArgumentException("Conta de origem não encontrada para o usuário");
        }

        if (!accountLookup.belongsTo(transfer.getDestinationAccountId(), userId)) {
            throw new IllegalArgumentException("Conta de destino não encontrada para o usuário");
        }

        Transfer saved = transferRepository.save(transfer);
        return TransferResponse.from(saved);
    }
}
