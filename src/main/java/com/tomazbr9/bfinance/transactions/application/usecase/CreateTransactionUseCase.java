package com.tomazbr9.bfinance.transactions.application.usecase;
import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.categories.CategoryLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.CreateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.dto.TransactionResponse;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class CreateTransactionUseCase {
    private final TransactionRepository repository;
    private final CurrentUserProvider currentUser;
    private final AccountLookup accounts;
    private final CategoryLookup categories;
    public CreateTransactionUseCase(TransactionRepository repository, CurrentUserProvider currentUser, AccountLookup accounts, CategoryLookup categories) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.accounts = accounts;
        this.categories = categories;
    }
    @Transactional
    public TransactionResponse execute(CreateTransactionCommand c) {
        UUID userId = currentUser.getCurrentUserId();
        FinancialTransaction t = FinancialTransaction.create(userId, c.accountId(), c.categoryId(), c.description(), c.amount(), c.date(), c.type());
        if (!accounts.belongsTo(t.getAccountId(), userId)) throw new IllegalArgumentException("Conta não encontrada para o usuário");
        if (!categories.belongsTo(t.getCategoryId(), userId)) throw new IllegalArgumentException("Categoria não encontrada para o usuário");
        return TransactionResponse.from(repository.save(t));
    }
}
