package com.tomazbr9.bfinance.categories.domain.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {
    private final UUID userId = UUID.randomUUID();

    @Test
    void createsMainCategoryAndNormalizesName() {
        Category category = Category.create(userId, "  Alimentação  ", "food", null);
        assertNotNull(category.getId());
        assertEquals(userId, category.getUserId());
        assertEquals("Alimentação", category.getName());
        assertNull(category.getParentId());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> Category.create(userId, "   ", "food", null));
    }

    @Test
    void rejectsMissingOwner() {
        assertThrows(IllegalArgumentException.class,
                () -> Category.create(null, "Alimentação", "food", null));
    }

    @Test
    void rejectsMissingIcon() {
        assertThrows(IllegalArgumentException.class,
                () -> Category.create(userId, "Alimentação", " ", null));
    }

    @Test
    void rejectsNameLongerThanDatabaseColumn() {
        assertThrows(IllegalArgumentException.class,
                () -> Category.create(userId, "a".repeat(51), "food", null));
    }

    @Test
    void restoreRejectsSelfParent() {
        UUID id = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> Category.restore(id, userId, "Alimentação", "food", id));
    }
}
