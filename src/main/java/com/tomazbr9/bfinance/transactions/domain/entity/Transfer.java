package com.tomazbr9.bfinance.transactions.domain.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public class Transfer {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");

    private final UUID id;
    private final UUID userId;
    private final UUID sourceAccountId;
    private final UUID destinationAccountId;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String description;
    private final boolean deleted;

    private Transfer(
            UUID id,
            UUID userId,
            UUID sourceAccountId,
            UUID destinationAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            boolean deleted
    ) {
        if (id == null || userId == null || sourceAccountId == null
                || destinationAccountId == null || date == null) {
            throw new IllegalArgumentException("Dados obrigatórios da transferência não informados");
        }

        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException("As contas de origem e destino devem ser diferentes");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("O valor da transferência deve ser maior que zero");
        }

        BigDecimal normalizedAmount;

        try {
            normalizedAmount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("O valor deve ter no máximo duas casas decimais");
        }

        if (normalizedAmount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("O valor excede o limite permitido");
        }

        String normalizedDescription = description == null ? null : description.trim();

        if (normalizedDescription != null && normalizedDescription.length() > 255) {
            throw new IllegalArgumentException("A descrição deve ter até 255 caracteres");
        }

        this.id = id;
        this.userId = userId;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = normalizedAmount;
        this.date = date;
        this.description = normalizedDescription == null || normalizedDescription.isEmpty()
                ? null
                : normalizedDescription;
        this.deleted = deleted;
    }

    public static Transfer create(
            UUID userId,
            UUID sourceAccountId,
            UUID destinationAccountId,
            BigDecimal amount,
            LocalDate date,
            String description
    ) {
        return new Transfer(
                UUID.randomUUID(), userId, sourceAccountId,
                destinationAccountId, amount, date, description, false
        );
    }

    public static Transfer restore(
            UUID id,
            UUID userId,
            UUID sourceAccountId,
            UUID destinationAccountId,
            BigDecimal amount,
            LocalDate date,
            String description
    ) {
        return restore(
                id, userId, sourceAccountId, destinationAccountId,
                amount, date, description, false
        );
    }

    public static Transfer restore(
            UUID id,
            UUID userId,
            UUID sourceAccountId,
            UUID destinationAccountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            boolean deleted
    ) {
        return new Transfer(
                id, userId, sourceAccountId, destinationAccountId,
                amount, date, description, deleted
        );
    }

    public Transfer update(
            UUID newSourceAccountId,
            UUID newDestinationAccountId,
            BigDecimal newAmount,
            LocalDate newDate,
            String newDescription
    ) {
        ensureActive();

        return new Transfer(
                id, userId, newSourceAccountId, newDestinationAccountId,
                newAmount, newDate, newDescription, false
        );
    }

    public Transfer markDeleted() {
        ensureActive();

        return new Transfer(
                id, userId, sourceAccountId, destinationAccountId,
                amount, date, description, true
        );
    }

    private void ensureActive() {
        if (deleted) {
            throw new IllegalStateException("Transferência excluída não pode ser alterada");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getSourceAccountId() {
        return sourceAccountId;
    }

    public UUID getDestinationAccountId() {
        return destinationAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
