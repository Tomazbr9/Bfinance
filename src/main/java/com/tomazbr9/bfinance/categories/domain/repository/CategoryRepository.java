package com.tomazbr9.bfinance.categories.domain.repository;

import com.tomazbr9.bfinance.categories.domain.entity.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {
    Optional<Category> findById(UUID id);
    Optional<Category> findByIdAndUserId(UUID id, UUID userId);
    List<Category> findAllByUserId(UUID userId);
    boolean existsByUserIdAndParentIdAndNameIgnoreCase(UUID userId, UUID parentId, String name);
    boolean existsSiblingNameExcludingId(UUID userId, UUID parentId, String name, UUID excludedId);
    Category save(Category category);
    int deleteIfOwnedAndWithoutChildren(UUID id, UUID userId);
}
