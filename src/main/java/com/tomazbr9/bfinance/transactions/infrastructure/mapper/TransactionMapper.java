package com.tomazbr9.bfinance.transactions.infrastructure.mapper;
import com.tomazbr9.bfinance.transactions.domain.entity.FinancialTransaction;
import com.tomazbr9.bfinance.transactions.infrastructure.entity.TransactionJpaEntity;
public final class TransactionMapper {
    private TransactionMapper() {
    }

    public static TransactionJpaEntity toJpa(FinancialTransaction t) {
        return TransactionJpaEntity.builder().id(t.getId()).userId(t.getUserId()).accountId(t.getAccountId()).categoryId(t.getCategoryId()).description(t.getDescription()).amount(t.getAmount()).date(t.getDate()).type(t.getType()).build();
    }

    public static FinancialTransaction toDomain(TransactionJpaEntity e) {
        return FinancialTransaction.restore(e.getId(), e.getUserId(), e.getAccountId(), e.getCategoryId(), e.getDescription(), e.getAmount(), e.getDate(), e.getType());
    }
}
