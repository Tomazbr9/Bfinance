package com.tomazbr9.bfinance.categories.presentation.controller;

import com.tomazbr9.bfinance.categories.application.command.CreateCategoryCommand;
import com.tomazbr9.bfinance.categories.application.command.UpdateCategoryCommand;
import com.tomazbr9.bfinance.categories.application.dto.CategoryDetailsResponse;
import com.tomazbr9.bfinance.categories.application.dto.CategoryResponse;
import com.tomazbr9.bfinance.categories.application.usecase.CreateCategoryUseCase;
import com.tomazbr9.bfinance.categories.application.usecase.DeleteCategoryUseCase;
import com.tomazbr9.bfinance.categories.application.usecase.ListCategoriesUseCase;
import com.tomazbr9.bfinance.categories.application.usecase.UpdateCategoryUseCase;
import com.tomazbr9.bfinance.categories.presentation.request.CreateCategoryRequest;
import com.tomazbr9.bfinance.categories.presentation.request.UpdateCategoryRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CreateCategoryUseCase createCategoryUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;
    private final ListCategoriesUseCase listCategoriesUseCase;
    private final UpdateCategoryUseCase updateCategoryUseCase;

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@RequestBody @Valid CreateCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                createCategoryUseCase.execute(new CreateCategoryCommand(request.name(), request.iconUrl(), request.parentId())));
    }

    @GetMapping
    public ResponseEntity<List<CategoryDetailsResponse>> listCategories() {
        return ResponseEntity.ok(listCategoriesUseCase.execute());
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryDetailsResponse> updateCategory(
            @PathVariable UUID categoryId, @RequestBody @Valid UpdateCategoryRequest request) {
        return ResponseEntity.ok(updateCategoryUseCase.execute(
                categoryId, new UpdateCategoryCommand(request.name(), request.iconUrl())));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID categoryId) {
        deleteCategoryUseCase.execute(categoryId);
        return ResponseEntity.noContent().build();
    }
}
