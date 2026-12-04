package com.tomazbr9.bfinance.transactions.application.usecase;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.dto.TransactionResponse;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class ListTransactionsUseCase {
    private final TransactionRepository repository;
    private final CurrentUserProvider currentUser;
    public ListTransactionsUseCase(TransactionRepository repository, CurrentUserProvider currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }
    @Transactional(readOnly = true)
    public List<TransactionResponse> execute() {
        return repository.findAllByUserId(currentUser.getCurrentUserId()).stream().map(TransactionResponse::from).toList();
    }
}
