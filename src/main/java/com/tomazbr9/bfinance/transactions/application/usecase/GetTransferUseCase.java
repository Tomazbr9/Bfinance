package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.dto.TransferResponse;
import com.tomazbr9.bfinance.transactions.application.exception.TransferNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetTransferUseCase {

    private final TransferRepository transferRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetTransferUseCase(
            TransferRepository transferRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.transferRepository = transferRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public TransferResponse execute(UUID transferId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        return transferRepository.findByIdAndUserId(transferId, userId)
                .map(TransferResponse::from)
                .orElseThrow(TransferNotFoundException::new);
    }
}
