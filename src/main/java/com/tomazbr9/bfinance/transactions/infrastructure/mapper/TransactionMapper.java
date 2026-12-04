package com.tomazbr9.bfinance.transactions.infrastructure.mapper;

import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.infrastructure.entity.TransactionJpaEntity;

public final class TransactionMapper {

    private TransactionMapper() {
    }

    public static TransactionJpaEntity toJpa(FinancialTransaction transaction) {
        return TransactionJpaEntity.builder()
                .id(transaction.getId())
                .userId(transaction.getUserId())
                .accountId(transaction.getAccountId())
                .categoryId(transaction.getCategoryId())
                .description(transaction.getDescription())
                .amount(transaction.getAmount())
                .date(transaction.getDate())
                .type(transaction.getType())
                .deleted(transaction.isDeleted())
                .build();
    }

    public static FinancialTransaction toDomain(TransactionJpaEntity entity) {
        return FinancialTransaction.restore(
                entity.getId(),
                entity.getUserId(),
                entity.getAccountId(),
                entity.getCategoryId(),
                entity.getDescription(),
                entity.getAmount(),
                entity.getDate(),
                entity.getType(),
                entity.isDeleted()
        );
    }
}
