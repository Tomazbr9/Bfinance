package com.tomazbr9.bfinance.transactions.domain.entity;

import com.tomazbr9.bfinance.transactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public class FinancialTransaction {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");

    private final UUID id;
    private final UUID userId;
    private final UUID accountId;
    private final UUID categoryId;
    private final String description;
    private final BigDecimal amount;
    private final LocalDate date;
    private final TransactionType type;
    private final boolean deleted;

    private FinancialTransaction(
            UUID id,
            UUID userId,
            UUID accountId,
            UUID categoryId,
            String description,
            BigDecimal amount,
            LocalDate date,
            TransactionType type,
            boolean deleted
    ) {
        if (id == null || userId == null || accountId == null
                || categoryId == null || date == null || type == null) {
            throw new IllegalArgumentException("Campos obrigatórios não informados");
        }

        if (description == null || description.isBlank()
                || description.trim().length() > 255) {
            throw new IllegalArgumentException("Descrição inválida");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }

        BigDecimal normalizedAmount;

        try {
            normalizedAmount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Valor deve ter até duas casas decimais");
        }

        if (normalizedAmount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Valor excede o limite");
        }

        this.id = id;
        this.userId = userId;
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.description = description.trim();
        this.amount = normalizedAmount;
        this.date = date;
        this.type = type;
        this.deleted = deleted;
    }

    public static FinancialTransaction create(
            UUID userId,
            UUID accountId,
            UUID categoryId,
            String description,
            BigDecimal amount,
            LocalDate date,
            TransactionType type
    ) {
        return new FinancialTransaction(
                UUID.randomUUID(), userId, accountId, categoryId,
                description, amount, date, type, false
        );
    }

    public static FinancialTransaction restore(
            UUID id,
            UUID userId,
            UUID accountId,
            UUID categoryId,
            String description,
            BigDecimal amount,
            LocalDate date,
            TransactionType type
    ) {
        return restore(id, userId, accountId, categoryId, description, amount, date, type, false);
    }

    public static FinancialTransaction restore(
            UUID id,
            UUID userId,
            UUID accountId,
            UUID categoryId,
            String description,
            BigDecimal amount,
            LocalDate date,
            TransactionType type,
            boolean deleted
    ) {
        return new FinancialTransaction(
                id, userId, accountId, categoryId, description, amount, date, type, deleted
        );
    }

    public FinancialTransaction update(
            UUID newAccountId,
            UUID newCategoryId,
            String newDescription,
            BigDecimal newAmount,
            LocalDate newDate,
            TransactionType newType
    ) {
        ensureActive();

        return new FinancialTransaction(
                id, userId, newAccountId, newCategoryId,
                newDescription, newAmount, newDate, newType, false
        );
    }

    public FinancialTransaction markDeleted() {
        ensureActive();

        return new FinancialTransaction(
                id, userId, accountId, categoryId,
                description, amount, date, type, true
        );
    }

    private void ensureActive() {
        if (deleted) {
            throw new IllegalStateException("Transação excluída não pode ser alterada");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public TransactionType getType() {
        return type;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
