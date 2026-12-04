package com.tomazbr9.bfinance.investments.application;

import com.tomazbr9.bfinance.investments.domain.Investment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvestmentResponse(
        UUID id,
        String name,
        BigDecimal initialAmount,
        LocalDate referenceDate,
        BigDecimal appliedAmount,
        BigDecimal redeemedAmount,
        BigDecimal balance
) {

    public static InvestmentResponse from(
            Investment investment,
            LocalDate date,
            BigDecimal applied,
            BigDecimal redeemed
    ) {
        return new InvestmentResponse(
                investment.id(),
                investment.name(),
                investment.initialAmount(),
                date,
                applied,
                redeemed,
                investment.initialAmount().add(applied).subtract(redeemed)
        );
    }
}
