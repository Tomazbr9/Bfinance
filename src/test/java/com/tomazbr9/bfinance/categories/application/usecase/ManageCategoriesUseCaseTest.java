package com.tomazbr9.bfinance.categories.application.usecase;

import com.tomazbr9.bfinance.categories.application.command.UpdateCategoryCommand;
import com.tomazbr9.bfinance.categories.application.exception.CategoryHasChildrenException;
import com.tomazbr9.bfinance.categories.application.exception.CategoryNotFoundException;
import com.tomazbr9.bfinance.categories.domain.entity.Category;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ManageCategoriesUseCaseTest {
    private final CategoryRepository repository = mock(CategoryRepository.class);
    private final CurrentUserProvider userProvider = mock(CurrentUserProvider.class);
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(userProvider.getCurrentUserId()).thenReturn(userId);
    }

    @Test
    void listsOnlyCategoriesProvidedForCurrentUser() {
        Category category = Category.create(userId, "Casa", "home", null);
        when(repository.findAllByUserId(userId)).thenReturn(List.of(category));

        var result = new ListCategoriesUseCase(repository, userProvider).execute();

        assertEquals(1, result.size());
        assertEquals(category.getId(), result.getFirst().id());
        verify(repository).findAllByUserId(userId);
    }

    @Test
    void updatesNameAndIconWithoutChangingParent() {
        Category root = Category.create(userId, "Casa", "home", null);
        when(repository.findByIdAndUserId(root.getId(), userId)).thenReturn(Optional.of(root));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        var response = new UpdateCategoryUseCase(repository, userProvider)
                .execute(root.getId(), new UpdateCategoryCommand(" Moradia ", "house"));

        assertEquals("Moradia", response.name());
        assertEquals("house", response.iconUrl());
        assertNull(response.parentId());
        verify(repository).save(root);
    }

    @Test
    void doesNotUpdateOtherUsersCategory() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () ->
                new UpdateCategoryUseCase(repository, userProvider)
                        .execute(id, new UpdateCategoryCommand("Casa", "home")));
        verify(repository, never()).save(any());
    }

    @Test
    void refusesToDeleteCategoryWithChildren() {
        Category parent = Category.create(userId, "Casa", "home", null);
        when(repository.findByIdAndUserId(parent.getId(), userId)).thenReturn(Optional.of(parent));
        when(repository.deleteIfOwnedAndWithoutChildren(parent.getId(), userId)).thenReturn(0);

        assertThrows(CategoryHasChildrenException.class, () ->
                new DeleteCategoryUseCase(repository, userProvider).execute(parent.getId()));
    }

    @Test
    void deletesOnlyOwnedChildlessCategory() {
        Category child = Category.create(userId, "Luz", "light", UUID.randomUUID());
        when(repository.findByIdAndUserId(child.getId(), userId)).thenReturn(Optional.of(child));
        when(repository.deleteIfOwnedAndWithoutChildren(child.getId(), userId)).thenReturn(1);

        new DeleteCategoryUseCase(repository, userProvider).execute(child.getId());
        verify(repository).deleteIfOwnedAndWithoutChildren(child.getId(), userId);
    }

    @Test
    void doesNotDeleteAnotherUsersCategory() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () ->
                new DeleteCategoryUseCase(repository, userProvider).execute(id));
        verify(repository, never()).deleteIfOwnedAndWithoutChildren(any(), any());
    }
}
