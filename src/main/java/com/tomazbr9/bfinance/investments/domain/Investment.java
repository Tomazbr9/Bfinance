package com.tomazbr9.bfinance.investments.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public record Investment(UUID id, UUID userId, String name, BigDecimal initialAmount) {

    public Investment {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("Identificadores do investimento são obrigatórios");
        }

        if (name == null || name.isBlank() || name.trim().length() > 100) {
            throw new IllegalArgumentException("Nome do investimento deve ter entre 1 e 100 caracteres");
        }

        name = name.trim();
        initialAmount = Money.validate(initialAmount, false);
    }

    public static Investment create(UUID userId, String name, BigDecimal initialAmount) {
        return new Investment(UUID.randomUUID(), userId, name, initialAmount);
    }
}
