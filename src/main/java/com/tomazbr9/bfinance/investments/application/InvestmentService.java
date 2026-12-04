package com.tomazbr9.bfinance.investments.application;

import com.tomazbr9.bfinance.accounts.AccountLookup;
import com.tomazbr9.bfinance.investments.domain.Investment;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovement;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementRepository;
import com.tomazbr9.bfinance.investments.domain.InvestmentMovementType;
import com.tomazbr9.bfinance.investments.domain.InvestmentRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class InvestmentService {

    private final InvestmentRepository investmentRepository;
    private final InvestmentMovementRepository movementRepository;
    private final AccountLookup accountLookup;
    private final CurrentUserProvider currentUserProvider;

    public InvestmentService(
            InvestmentRepository investmentRepository,
            InvestmentMovementRepository movementRepository,
            AccountLookup accountLookup,
            CurrentUserProvider currentUserProvider
    ) {
        this.investmentRepository = investmentRepository;
        this.movementRepository = movementRepository;
        this.accountLookup = accountLookup;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public InvestmentResponse create(String name, BigDecimal initialAmount) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Investment investment = Investment.create(userId, name, initialAmount);
        investmentRepository.save(investment);

        return InvestmentResponse.from(
                investment, LocalDate.now(), BigDecimal.ZERO, BigDecimal.ZERO
        );
    }

    @Transactional(readOnly = true)
    public List<InvestmentResponse> list(LocalDate referenceDate) {
        UUID userId = currentUserProvider.getCurrentUserId();

        return investmentRepository.findAllByUserId(userId)
                .stream()
                .map(investment -> balanceOf(investment, referenceDate))
                .toList();
    }

    @Transactional(readOnly = true)
    public InvestmentResponse get(UUID investmentId, LocalDate referenceDate) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Investment investment = investmentRepository.findByIdAndUserId(investmentId, userId)
                .orElseThrow(InvestmentNotFoundException::new);

        return balanceOf(investment, referenceDate);
    }

    @Transactional(readOnly = true)
    public List<InvestmentMovementResponse> movements(UUID investmentId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        requireInvestment(investmentId, userId);

        return movementRepository.findAllByInvestment(investmentId, userId)
                .stream()
                .map(InvestmentMovementResponse::from)
                .toList();
    }

    @Transactional
    public InvestmentMovementResponse registerMovement(
            UUID investmentId,
            UUID accountId,
            InvestmentMovementType type,
            BigDecimal amount,
            LocalDate date
    ) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // Serializes concurrent movements affecting the same investment.
        Investment investment = investmentRepository.findByIdAndUserIdForUpdate(investmentId, userId)
                .orElseThrow(InvestmentNotFoundException::new);

        if (accountId == null || !accountLookup.belongsTo(accountId, userId)) {
            throw new IllegalArgumentException("Conta não encontrada para o usuário");
        }

        InvestmentMovement movement = InvestmentMovement.create(
                userId, investmentId, accountId, type, amount, date
        );

        validateBalanceTimeline(investment, movement);
        movementRepository.save(movement);

        return InvestmentMovementResponse.from(movement);
    }

    private InvestmentResponse balanceOf(Investment investment, LocalDate referenceDate) {
        UUID investmentId = investment.id();
        UUID userId = investment.userId();

        BigDecimal applied = movementRepository.sumByInvestmentTypeUntil(
                investmentId, userId, InvestmentMovementType.APPLICATION, referenceDate
        );

        BigDecimal redeemed = movementRepository.sumByInvestmentTypeUntil(
                investmentId, userId, InvestmentMovementType.REDEMPTION, referenceDate
        );

        return InvestmentResponse.from(investment, referenceDate, applied, redeemed);
    }

    private void requireInvestment(UUID investmentId, UUID userId) {
        investmentRepository.findByIdAndUserId(investmentId, userId)
                .orElseThrow(InvestmentNotFoundException::new);
    }

    /**
     * Replays every effective date, including future scheduled movements.
     * Applications precede redemptions on the same date because the system
     * uses day-level balances rather than intraday movement ordering.
     */
    private void validateBalanceTimeline(Investment investment, InvestmentMovement candidate) {
        List<InvestmentMovement> movements = new ArrayList<>(
                movementRepository.findAllByInvestment(investment.id(), investment.userId())
        );

        movements.add(candidate);
        movements.sort(
                Comparator.comparing(InvestmentMovement::date)
                        .thenComparing(movement ->
                                movement.type() == InvestmentMovementType.APPLICATION ? 0 : 1
                        )
        );

        BigDecimal balance = investment.initialAmount();

        for (InvestmentMovement movement : movements) {
            balance = movement.type() == InvestmentMovementType.APPLICATION
                    ? balance.add(movement.amount())
                    : balance.subtract(movement.amount());

            if (balance.signum() < 0) {
                throw new IllegalArgumentException(
                        "Resgate excede o saldo investido disponível na data informada"
                );
            }
        }
    }
}
