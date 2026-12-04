package com.tomazbr9.bfinance.categories.infrastructure.persistence;

import com.tomazbr9.bfinance.categories.infrastructure.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, UUID> {
    Optional<CategoryJpaEntity> findByIdAndUserId(UUID id, UUID userId);
    List<CategoryJpaEntity> findAllByUserIdOrderByNameAsc(UUID userId);
    boolean existsByUserIdAndParentIdAndNameIgnoreCase(UUID userId, UUID parentId, String name);

    @Query("""
            SELECT COUNT(c) > 0 FROM CategoryJpaEntity c
            WHERE c.userId = :userId AND c.id <> :excludedId
              AND ((:parentId IS NULL AND c.parentId IS NULL) OR c.parentId = :parentId)
              AND lower(c.name) = lower(:name)
            """)
    boolean existsSiblingNameExcludingId(@Param("userId") UUID userId, @Param("parentId") UUID parentId,
                                         @Param("name") String name, @Param("excludedId") UUID excludedId);

    @Modifying
    @Query("""
            DELETE FROM CategoryJpaEntity c
            WHERE c.id = :id AND c.userId = :userId
              AND NOT EXISTS (
                  SELECT child.id FROM CategoryJpaEntity child
                  WHERE child.parentId = c.id
              )
            """)
    int deleteIfOwnedAndWithoutChildren(@Param("id") UUID id, @Param("userId") UUID userId);
}
