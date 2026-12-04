package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.dto.TransferResponse;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListTransfersUseCase {

    private final TransferRepository transferRepository;
    private final CurrentUserProvider currentUserProvider;

    public ListTransfersUseCase(
            TransferRepository transferRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.transferRepository = transferRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> execute() {
        return transferRepository.findAllByUserId(currentUserProvider.getCurrentUserId())
                .stream()
                .map(TransferResponse::from)
                .toList();
    }
}
