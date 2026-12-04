package com.tomazbr9.bfinance.transactions.application.usecase;
import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.categories.CategoryLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.CreateTransactionCommand;
import com.tomazbr9.bfinance.transactions.application.exception.TransactionNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;
import com.tomazbr9.bfinance.transactions.domain.repository.TransactionRepository;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
class TransactionUseCasesTest {
    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final CurrentUserProvider currentUser = mock(CurrentUserProvider.class);
    private final AccountLookup accounts = mock(AccountLookup.class);
    private final CategoryLookup categories = mock(CategoryLookup.class);
    private final UUID user = UUID.randomUUID(), account = UUID.randomUUID(), category = UUID.randomUUID();
    private CreateTransactionCommand command() {
        return new CreateTransactionCommand(account, category, "Mercado", new BigDecimal("50.00"), LocalDate.of(2026, 12, 4), TransactionType.EXPENSE);
    }

    @BeforeEach
    void setup() {
        when(currentUser.getCurrentUserId()).thenReturn(user);
    }

    @Test
    void createsOwnedTransaction() {
        when(accounts.belongsTo(account, user)).thenReturn(true);
        when(categories.belongsTo(category, user)).thenReturn(true);
        when(repository.save(any())).thenAnswer(i->i.getArgument(0));
        var response = new CreateTransactionUseCase(repository, currentUser, accounts, categories).execute(command());
        assertEquals(new BigDecimal("50.00"), response.amount());
        verify(repository).save(argThat(t->t.getUserId().equals(user)));
    }

    @Test
    void rejectsForeignAccount() {
        assertThrows(IllegalArgumentException.class, ()->new CreateTransactionUseCase(repository, currentUser, accounts, categories).execute(command()));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsForeignCategory() {
        when(accounts.belongsTo(account, user)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, ()->new CreateTransactionUseCase(repository, currentUser, accounts, categories).execute(command()));
        verify(repository, never()).save(any());
    }

    @Test
    void listsOwnedRecords() {
        var entity = FinancialTransaction.create(user, account, category, "Salário", BigDecimal.TEN, LocalDate.now(), TransactionType.INCOME);
        when(repository.findAllByUserId(user)).thenReturn(List.of(entity));
        assertEquals(entity.getId(), new ListTransactionsUseCase(repository, currentUser).execute().getFirst().id());
        verify(repository).findAllByUserId(user);
    }

    @Test
    void hidesForeignRecord() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndUserId(id, user)).thenReturn(Optional.empty());
        assertThrows(TransactionNotFoundException.class, ()->new GetTransactionUseCase(repository, currentUser).execute(id));
    }
}
