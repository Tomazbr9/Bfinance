package com.tomazbr9.bfinance.accounts.domain.entity;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {
    private UUID id;
    private UUID userId;
    private String name;
    private BigDecimal initialBalance;

    public static Account create(UUID userId, String name, BigDecimal initialBalance) {
        Account account = new Account();
        account.id = UUID.randomUUID();
        account.userId = requireId(userId, "Usuário obrigatório");
        account.name = validateName(name);
        account.initialBalance = requireBalance(initialBalance == null ? BigDecimal.ZERO : initialBalance);
        return account;
    }

    public static Account restore(UUID id, UUID userId, String name, BigDecimal initialBalance) {
        Account account = new Account();
        account.id = requireId(id, "Identificador obrigatório");
        account.userId = requireId(userId, "Usuário obrigatório");
        account.name = validateName(name);
        account.initialBalance = requireBalance(initialBalance);
        return account;
    }

    public void update(String name, BigDecimal initialBalance) {
        String validName = validateName(name);
        BigDecimal validBalance = requireBalance(initialBalance);
        this.name = validName;
        this.initialBalance = validBalance;
    }

    private static UUID requireId(UUID value, String message) {
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }

    private static String validateName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Nome da conta é obrigatório");
        }
        String normalized = value.trim();
        if (normalized.length() > 50) {
            throw new IllegalArgumentException("Nome da conta deve ter até 50 caracteres");
        }
        return normalized;
    }

    private static BigDecimal requireBalance(BigDecimal value) {
        if (value == null) throw new IllegalArgumentException("Saldo inicial é obrigatório");
        if (value.scale() > 2) {
            // Valores como 10.000 são válidos; apenas frações reais de centavos são rejeitadas.
            try {
                return value.setScale(2, java.math.RoundingMode.UNNECESSARY);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("Saldo inicial deve ter no máximo duas casas decimais");
            }
        }
        return value;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getName() { return name; }
    public BigDecimal getInitialBalance() { return initialBalance; }
}
