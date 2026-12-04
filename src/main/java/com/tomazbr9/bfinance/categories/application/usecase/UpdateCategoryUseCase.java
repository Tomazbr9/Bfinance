package com.tomazbr9.bfinance.categories.application.usecase;

import com.tomazbr9.bfinance.categories.application.command.UpdateCategoryCommand;
import com.tomazbr9.bfinance.categories.application.dto.CategoryDetailsResponse;
import com.tomazbr9.bfinance.categories.application.exception.CategoryNotFoundException;
import com.tomazbr9.bfinance.categories.domain.entity.Category;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateCategoryUseCase {
    private final CategoryRepository categoryRepository;
    private final CurrentUserProvider currentUserProvider;

    public UpdateCategoryUseCase(CategoryRepository categoryRepository, CurrentUserProvider currentUserProvider) {
        this.categoryRepository = categoryRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public CategoryDetailsResponse execute(UUID id, UpdateCategoryCommand command) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(CategoryNotFoundException::new);

        category.updateDetails(command.name(), command.iconUrl());
        if (categoryRepository.existsSiblingNameExcludingId(
                userId, category.getParentId(), category.getName(), id)) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome neste nível");
        }

        Category saved = categoryRepository.save(category);
        return new CategoryDetailsResponse(saved.getId(), saved.getName(), saved.getIconUrl(), saved.getParentId());
    }
}
