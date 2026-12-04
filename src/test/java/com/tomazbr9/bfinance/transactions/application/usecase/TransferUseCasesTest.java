package com.tomazbr9.bfinance.transactions.application.usecase;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import com.tomazbr9.bfinance.transactions.application.command.CreateTransferCommand;
import com.tomazbr9.bfinance.transactions.application.exception.TransferNotFoundException;
import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.domain.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class TransferUseCasesTest {

    private final TransferRepository repository = mock(TransferRepository.class);
    private final AccountLookup accountLookup = mock(AccountLookup.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private final UUID userId = UUID.randomUUID();
    private final UUID sourceId = UUID.randomUUID();
    private final UUID destinationId = UUID.randomUUID();
    private final LocalDate date = LocalDate.of(2026, 12, 4);

    private final CreateTransferUseCase createUseCase = new CreateTransferUseCase(
            repository, accountLookup, currentUserProvider
    );

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
    }

    private CreateTransferCommand createCommand() {
        return new CreateTransferCommand(
                sourceId, destinationId, new BigDecimal("45.50"), date, "Entre contas"
        );
    }

    @Test
    void createsTransferOwnedByCurrentUser() {
        when(accountLookup.belongsTo(sourceId, userId)).thenReturn(true);
        when(accountLookup.belongsTo(destinationId, userId)).thenReturn(true);
        when(repository.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = createUseCase.execute(createCommand());

        assertEquals(sourceId, result.sourceAccountId());
        assertEquals(destinationId, result.destinationAccountId());
        assertEquals(new BigDecimal("45.50"), result.amount());

        verify(repository).save(argThat(transfer -> transfer.getUserId().equals(userId)));
    }

    @Test
    void rejectsSourceAccountFromAnotherUser() {
        assertThrows(IllegalArgumentException.class, () -> createUseCase.execute(createCommand()));

        verify(repository, never()).save(any(Transfer.class));
    }

    @Test
    void rejectsDestinationAccountFromAnotherUser() {
        when(accountLookup.belongsTo(sourceId, userId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> createUseCase.execute(createCommand()));

        verify(repository, never()).save(any(Transfer.class));
    }

    @Test
    void rejectsSameAccountBeforeRepositoryAccess() {
        var command = new CreateTransferCommand(
                sourceId, sourceId, BigDecimal.TEN, date, null
        );

        assertThrows(IllegalArgumentException.class, () -> createUseCase.execute(command));

        verifyNoInteractions(accountLookup, repository);
    }

    @Test
    void listsTransfersOnlyForAuthenticatedUser() {
        Transfer transfer = Transfer.create(
                userId, sourceId, destinationId, BigDecimal.TEN, date, null
        );

        when(repository.findAllByUserId(userId)).thenReturn(List.of(transfer));

        var results = new ListTransfersUseCase(repository, currentUserProvider).execute();

        assertEquals(1, results.size());
        assertEquals(transfer.getId(), results.getFirst().id());
        verify(repository).findAllByUserId(userId);
    }

    @Test
    void doesNotRevealAnotherUsersTransfer() {
        UUID transferId = UUID.randomUUID();

        when(repository.findByIdAndUserId(transferId, userId)).thenReturn(Optional.empty());

        assertThrows(TransferNotFoundException.class, () ->
                new GetTransferUseCase(repository, currentUserProvider).execute(transferId)
        );

        verify(repository).findByIdAndUserId(transferId, userId);
    }
}
