package com.tomazbr9.bfinance.transactions.domain.repository;

import com.tomazbr9.bfinance.transactions.domain.entity.Transfer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepository {

    Transfer save(Transfer transfer);

    Transfer update(Transfer transfer);

    Optional<Transfer> findByIdAndUserId(UUID transferId, UUID userId);

    List<Transfer> findAllByUserId(UUID userId);

    BigDecimal sumIncomingUntil(UUID accountId, UUID userId, LocalDate referenceDate);

    BigDecimal sumOutgoingUntil(UUID accountId, UUID userId, LocalDate referenceDate);
}
