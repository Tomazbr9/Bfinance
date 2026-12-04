package com.tomazbr9.bfinance.accounts.application.usecase;

import com.tomazbr9.bfinance.accounts.application.command.UpdateAccountCommand;
import com.tomazbr9.bfinance.accounts.application.exception.AccountNotFoundException;
import com.tomazbr9.bfinance.accounts.domain.entity.Account;
import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ManageAccountsUseCaseTest {
    private final AccountRepository repository = mock(AccountRepository.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setup() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
    }

    @Test
    void listsCurrentUsersAccounts() {
        Account account = Account.create(userId, "Nubank", BigDecimal.ZERO);
        when(repository.findAllByUserId(userId)).thenReturn(List.of(account));
        var list = new ListAccountsUseCase(repository, currentUserProvider).execute();
        assertEquals(1, list.size());
        assertEquals(account.getId(), list.getFirst().id());
        verify(repository).findAllByUserId(userId);
    }

    @Test
    void updatesOwnedAccount() {
        Account account = Account.create(userId, "Nubank", BigDecimal.ZERO);
        when(repository.findByIdAndUserId(account.getId(), userId)).thenReturn(Optional.of(account));
        when(repository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = new UpdateAccountUseCase(repository, currentUserProvider)
                .execute(account.getId(), new UpdateAccountCommand(" Inter ", new BigDecimal("25.00")));

        assertEquals("Inter", response.name());
        assertEquals(0, new BigDecimal("25.00").compareTo(response.initialBalance()));
        verify(repository).save(account);
    }

    @Test
    void refusesToUpdateOtherUsersAccount() {
        UUID accountId = UUID.randomUUID();
        when(repository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () ->
                new UpdateAccountUseCase(repository, currentUserProvider)
                        .execute(accountId, new UpdateAccountCommand("Inter", BigDecimal.ZERO)));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsBlankNameOnUpdate() {
        Account account = Account.create(userId, "Nubank", BigDecimal.ZERO);
        when(repository.findByIdAndUserId(account.getId(), userId)).thenReturn(Optional.of(account));

        assertThrows(IllegalArgumentException.class, () ->
                new UpdateAccountUseCase(repository, currentUserProvider)
                        .execute(account.getId(), new UpdateAccountCommand("  ", BigDecimal.ZERO)));
        verify(repository, never()).save(any());
    }
}
