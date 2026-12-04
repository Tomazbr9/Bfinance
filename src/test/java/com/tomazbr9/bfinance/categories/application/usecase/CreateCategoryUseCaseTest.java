package com.tomazbr9.bfinance.categories.application.usecase;

import com.tomazbr9.bfinance.categories.application.command.CreateCategoryCommand;
import com.tomazbr9.bfinance.categories.application.exception.CategoryNotFoundException;
import com.tomazbr9.bfinance.categories.domain.entity.Category;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CreateCategoryUseCaseTest {
    private final CategoryRepository repository = mock(CategoryRepository.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final CreateCategoryUseCase useCase = new CreateCategoryUseCase(repository, currentUserProvider);
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setup() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
    }

    @Test
    void createsRootCategoryForAuthenticatedUser() {
        when(repository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = useCase.execute(new CreateCategoryCommand(" Alimentação ", "food", null));

        assertEquals("Alimentação", result.name());
        verify(repository).existsByUserIdAndParentIdAndNameIgnoreCase(userId, null, "Alimentação");
        verify(repository).save(argThat(c -> c.getUserId().equals(userId) && c.getParentId() == null));
    }

    @Test
    void createsChildOfOwnedRoot() {
        Category parent = Category.create(userId, "Alimentação", "food", null);
        when(repository.findByIdAndUserId(parent.getId(), userId)).thenReturn(Optional.of(parent));
        when(repository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(new CreateCategoryCommand("Mercado", "basket", parent.getId()));

        verify(repository).save(argThat(c -> parent.getId().equals(c.getParentId())));
    }

    @Test
    void rejectsParentNotOwnedByUserOrMissing() {
        UUID parentId = UUID.randomUUID();
        when(repository.findByIdAndUserId(parentId, userId)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class,
                () -> useCase.execute(new CreateCategoryCommand("Mercado", "basket", parentId)));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsMoreThanTwoLevels() {
        Category root = Category.create(userId, "Alimentação", "food", null);
        Category child = Category.create(userId, "Mercado", "basket", root.getId());
        when(repository.findByIdAndUserId(child.getId(), userId)).thenReturn(Optional.of(child));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new CreateCategoryCommand("Hortifruti", "fruit", child.getId())));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsDuplicateAtSameLevel() {
        when(repository.existsByUserIdAndParentIdAndNameIgnoreCase(userId, null, "Alimentação"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new CreateCategoryCommand(" Alimentação ", "food", null)));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsInvalidNameWithoutSaving() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new CreateCategoryCommand(" ", "food", null)));
        verify(repository, never()).save(any());
    }
}
