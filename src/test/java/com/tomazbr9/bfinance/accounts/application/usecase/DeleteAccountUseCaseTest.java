package com.tomazbr9.bfinance.accounts.application.usecase;

import com.tomazbr9.bfinance.accounts.application.exception.AccountNotFoundException;
import com.tomazbr9.bfinance.accounts.domain.repository.AccountRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DeleteAccountUseCaseTest {
    private AccountRepository repository;
    private CurrentUserProvider currentUserProvider;
    private DeleteAccountUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = mock(AccountRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);
        useCase = new DeleteAccountUseCase(repository, currentUserProvider);
    }

    @Test
    void shouldDeleteAccountBelongingToAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        when(repository.deleteByIdAndUserId(accountId, userId)).thenReturn(1);

        useCase.execute(accountId);

        verify(repository).deleteByIdAndUserId(accountId, userId);
    }

    @Test
    void shouldNotDeleteAccountThatIsNotOwnedByAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        when(repository.deleteByIdAndUserId(accountId, userId)).thenReturn(0);

        assertThrows(AccountNotFoundException.class, () -> useCase.execute(accountId));
        verify(repository).deleteByIdAndUserId(accountId, userId);
    }

    @Test
    void shouldNotDeleteNonexistentAccount() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);

        assertThrows(AccountNotFoundException.class, () -> useCase.execute(accountId));
        verify(repository).deleteByIdAndUserId(accountId, userId);
    }
}
