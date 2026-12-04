package com.tomazbr9.bfinance.transactions.infrastructure.mapper;

import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;
import com.tomazbr9.bfinance.transactions.infrastructure.entity.TransferJpaEntity;

public final class TransferMapper {

    private TransferMapper() {
    }

    public static TransferJpaEntity toJpa(Transfer transfer) {
        return TransferJpaEntity.builder()
                .id(transfer.getId())
                .userId(transfer.getUserId())
                .sourceAccountId(transfer.getSourceAccountId())
                .destinationAccountId(transfer.getDestinationAccountId())
                .amount(transfer.getAmount())
                .date(transfer.getDate())
                .description(transfer.getDescription())
                .deleted(transfer.isDeleted())
                .build();
    }

    public static Transfer toDomain(TransferJpaEntity entity) {
        return Transfer.restore(
                entity.getId(),
                entity.getUserId(),
                entity.getSourceAccountId(),
                entity.getDestinationAccountId(),
                entity.getAmount(),
                entity.getDate(),
                entity.getDescription(),
                entity.isDeleted()
        );
    }
}
