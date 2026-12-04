package com.tomazbr9.bfinance.categories.infrastructure.persistence;

import com.tomazbr9.bfinance.categories.domain.entity.Category;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import com.tomazbr9.bfinance.categories.infrastructure.entity.CategoryJpaEntity;
import com.tomazbr9.bfinance.categories.infrastructure.mapper.CategoryMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CategoryJpaRepositoryAdapter implements CategoryRepository {
    private final CategoryJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> findById(UUID id) {
        return repository.findById(id).map(CategoryMapper::toEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> findByIdAndUserId(UUID id, UUID userId) {
        return repository.findByIdAndUserId(id, userId).map(CategoryMapper::toEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAllByUserId(UUID userId) {
        return repository.findAllByUserIdOrderByNameAsc(userId).stream().map(CategoryMapper::toEntity).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUserIdAndParentIdAndNameIgnoreCase(UUID userId, UUID parentId, String name) {
        return repository.existsByUserIdAndParentIdAndNameIgnoreCase(userId, parentId, name);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsSiblingNameExcludingId(UUID userId, UUID parentId, String name, UUID excludedId) {
        return repository.existsSiblingNameExcludingId(userId, parentId, name, excludedId);
    }

    @Override
    @Transactional
    public Category save(Category category) {
        CategoryJpaEntity jpaEntity = CategoryMapper.toJpaEntity(category);
        if (!repository.existsById(jpaEntity.getId())) {
            entityManager.persist(jpaEntity);
            return category;
        }
        return CategoryMapper.toEntity(repository.save(jpaEntity));
    }

    @Override
    @Transactional
    public int deleteIfOwnedAndWithoutChildren(UUID id, UUID userId) {
        return repository.deleteIfOwnedAndWithoutChildren(id, userId);
    }
}
