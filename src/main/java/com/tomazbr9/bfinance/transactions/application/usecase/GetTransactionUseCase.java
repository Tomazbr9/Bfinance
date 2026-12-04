package com.tomazbr9.bfinance.transactions.application.usecase;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.dto.TransactionResponse;
import com.tomazbr9.bfinance.transactions.application.exception.TransactionNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class GetTransactionUseCase {
    private final TransactionRepository repository;
    private final CurrentUserProvider currentUser;
    public GetTransactionUseCase(TransactionRepository repository, CurrentUserProvider currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }
    @Transactional(readOnly = true)
    public TransactionResponse execute(UUID id) {
        return repository.findByIdAndUserId(id, currentUser.getCurrentUserId()).map(TransactionResponse::from).orElseThrow(TransactionNotFoundException::new);
    }
}
