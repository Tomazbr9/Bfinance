package com.tomazbr9.bfinance.investments.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvestmentRepository {

    Investment save(Investment investment);

    Optional<Investment> findByIdAndUserIdForUpdate(UUID investmentId, UUID userId);

    Optional<Investment> findByIdAndUserId(UUID investmentId, UUID userId);

    List<Investment> findAllByUserId(UUID userId);
}
