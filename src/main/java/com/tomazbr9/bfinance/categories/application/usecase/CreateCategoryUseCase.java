package com.tomazbr9.bfinance.categories.application.usecase;

import com.tomazbr9.bfinance.categories.application.command.CreateCategoryCommand;
import com.tomazbr9.bfinance.categories.application.dto.CategoryResponse;
import com.tomazbr9.bfinance.categories.application.exception.CategoryNotFoundException;
import com.tomazbr9.bfinance.categories.domain.entity.Category;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateCategoryUseCase {
    private final CategoryRepository categoryRepository;
    private final CurrentUserProvider currentUserProvider;

    public CreateCategoryUseCase(CategoryRepository categoryRepository, CurrentUserProvider currentUserProvider) {
        this.categoryRepository = categoryRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public CategoryResponse execute(CreateCategoryCommand command) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // A fábrica normaliza e valida os atributos antes de consultar o banco.
        Category category = Category.create(userId, command.name(), command.iconUrl(), command.parentId());

        if (category.getParentId() != null) {
            Category parent = categoryRepository.findByIdAndUserId(category.getParentId(), userId)
                    .orElseThrow(CategoryNotFoundException::new);
            if (parent.getParentId() != null) {
                throw new IllegalArgumentException("Uma subcategoria não pode ter subcategorias");
            }
        }

        if (categoryRepository.existsByUserIdAndParentIdAndNameIgnoreCase(
                userId, category.getParentId(), category.getName())) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome neste nível");
        }

        Category saved = categoryRepository.save(category);
        return new CategoryResponse(saved.getId(), saved.getName());
    }
}
