package com.tomazbr9.bfinance.investments.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

    private static final BigDecimal LIMIT = new BigDecimal("9999999999999.99");

    private Money() {
    }

    public static BigDecimal validate(BigDecimal amount, boolean strictlyPositive) {
        if (amount == null || amount.signum() < 0
                || (strictlyPositive && amount.signum() == 0)) {
            throw new IllegalArgumentException("Valor monetário inválido");
        }

        try {
            BigDecimal normalized = amount.setScale(2, RoundingMode.UNNECESSARY);

            if (normalized.compareTo(LIMIT) > 0) {
                throw new IllegalArgumentException("Valor excede o limite permitido");
            }

            return normalized;
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Valor deve ter no máximo duas casas decimais");
        }
    }
}
