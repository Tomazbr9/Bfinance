package com.tomazbr9.bfinance.investments.application;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.investments.domain.Investment;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovement;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementRepository;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import com.tomazbr9.bfinance.investments.domain.InvestmentRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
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

class InvestmentServiceTest {

    private final InvestmentRepository investments = mock(InvestmentRepository.class);
    private final InvestmentMovementRepository movements = mock(InvestmentMovementRepository.class);
    private final AccountLookup accounts = mock(AccountLookup.class);
    private final CurrentUserProvider currentUser = mock(CurrentUserProvider.class);

    private final InvestmentService service = new InvestmentService(
            investments, movements, accounts, currentUser
    );

    private final UUID userId = UUID.randomUUID();
    private final UUID investmentId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final LocalDate today = LocalDate.of(2026, 12, 4);

    private final Investment investment = new Investment(
            investmentId, userId, "Reserva", new BigDecimal("100.00")
    );

    @BeforeEach
    void setUp() {
        when(currentUser.getCurrentUserId()).thenReturn(userId);
    }

    @Test
    void createsInvestmentWithInitialAmountWithoutMovingBankAccount() {
        var result = service.create("  Reserva  ", new BigDecimal("100.00"));

        assertEquals("Reserva", result.name());
        assertEquals(new BigDecimal("100.00"), result.initialAmount());
        assertEquals(new BigDecimal("100.00"), result.balance());
        verify(investments).save(argThat(value -> value.userId().equals(userId)));
        verifyNoInteractions(movements, accounts);
    }

    @Test
    void calculatesInvestmentBalanceAtReferenceDate() {
        when(investments.findByIdAndUserId(investmentId, userId))
                .thenReturn(Optional.of(investment));

        when(movements.sumByInvestmentTypeUntil(
                investmentId, userId, InvestmentMovementType.APPLICATION, today
        )).thenReturn(new BigDecimal("80.00"));

        when(movements.sumByInvestmentTypeUntil(
                investmentId, userId, InvestmentMovementType.REDEMPTION, today
        )).thenReturn(new BigDecimal("25.00"));

        var result = service.get(investmentId, today);

        assertEquals(new BigDecimal("155.00"), result.balance());
    }

    @Test
    void rejectsUnknownOrForeignInvestment() {
        assertThrows(InvestmentNotFoundException.class, () ->
                service.get(investmentId, today)
        );

        verify(investments).findByIdAndUserId(investmentId, userId);
    }

    @Test
    void registersApplicationOnOwnedAccount() {
        ownedInvestmentAndAccount();

        var response = service.registerMovement(
                investmentId, accountId, InvestmentMovementType.APPLICATION,
                new BigDecimal("40.00"), today
        );

        assertEquals(InvestmentMovementType.APPLICATION, response.type());
        verify(movements).save(argThat(value ->
                value.investmentId().equals(investmentId) && value.userId().equals(userId)
        ));
    }

    @Test
    void rejectsRedemptionExceedingAvailableBalance() {
        ownedInvestmentAndAccount();

        assertThrows(IllegalArgumentException.class, () ->
                service.registerMovement(
                        investmentId, accountId, InvestmentMovementType.REDEMPTION,
                        new BigDecimal("101.00"), today
                )
        );

        verify(movements, never()).save(any());
    }

    @Test
    void rejectsRetroactiveRedemptionThatBreaksFutureSchedule() {
        ownedInvestmentAndAccount();
        var futureRedemption = movement(
                InvestmentMovementType.REDEMPTION,
                new BigDecimal("90.00"),
                today.plusDays(2)
        );

        when(movements.findAllByInvestment(investmentId, userId))
                .thenReturn(List.of(futureRedemption));

        assertThrows(IllegalArgumentException.class, () ->
                service.registerMovement(
                        investmentId, accountId, InvestmentMovementType.REDEMPTION,
                        new BigDecimal("20.00"), today
                )
        );

        verify(movements, never()).save(any());
    }

    @Test
    void futureApplicationCannotFundEarlierRedemption() {
        ownedInvestmentAndAccount();

        var futureApplication = movement(
                InvestmentMovementType.APPLICATION,
                new BigDecimal("100.00"),
                today.plusDays(2)
        );

        when(movements.findAllByInvestment(investmentId, userId))
                .thenReturn(List.of(futureApplication));

        assertThrows(IllegalArgumentException.class, () ->
                service.registerMovement(
                        investmentId, accountId, InvestmentMovementType.REDEMPTION,
                        new BigDecimal("120.00"), today.plusDays(1)
                )
        );

        verify(movements, never()).save(any());
    }

    @Test
    void rejectsAccountOwnedByDifferentUser() {
        when(investments.findByIdAndUserIdForUpdate(investmentId, userId))
                .thenReturn(Optional.of(investment));

        assertThrows(IllegalArgumentException.class, () ->
                service.registerMovement(
                        investmentId, accountId, InvestmentMovementType.APPLICATION,
                        BigDecimal.TEN, today
                )
        );

        verify(movements, never()).save(any());
    }

    @Test
    void listsOnlyOwnedInvestmentMovements() {
        when(investments.findByIdAndUserId(investmentId, userId))
                .thenReturn(Optional.of(investment));

        when(movements.findAllByInvestment(investmentId, userId))
                .thenReturn(List.of(movement(
                        InvestmentMovementType.APPLICATION, BigDecimal.TEN, today
                )));

        assertEquals(1, service.movements(investmentId).size());
        verify(movements).findAllByInvestment(investmentId, userId);
    }

    private void ownedInvestmentAndAccount() {
        when(investments.findByIdAndUserIdForUpdate(investmentId, userId))
                .thenReturn(Optional.of(investment));

        when(accounts.belongsTo(accountId, userId)).thenReturn(true);
    }

    private InvestmentMovement movement(
            InvestmentMovementType type,
            BigDecimal amount,
            LocalDate date
    ) {
        return InvestmentMovement.create(
                userId, investmentId, accountId, type, amount, date
        );
    }
}
