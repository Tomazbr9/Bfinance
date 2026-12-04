package com.tomazbr9.bfinance.categories.application.usecase;

import com.tomazbr9.bfinance.categories.application.dto.CategoryDetailsResponse;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import com.tomazbr9.bfinance.shared.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListCategoriesUseCase {
    private final CategoryRepository categoryRepository;
    private final CurrentUserProvider currentUserProvider;

    public ListCategoriesUseCase(CategoryRepository categoryRepository, CurrentUserProvider currentUserProvider) {
        this.categoryRepository = categoryRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<CategoryDetailsResponse> execute() {
        return categoryRepository.findAllByUserId(currentUserProvider.getCurrentUserId()).stream()
                .map(c -> new CategoryDetailsResponse(c.getId(), c.getName(), c.getIconUrl(), c.getParentId()))
                .toList();
    }
}
