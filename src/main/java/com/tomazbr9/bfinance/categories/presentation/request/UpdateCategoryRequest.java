package com.tomazbr9.bfinance.categories.presentation.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateCategoryRequest(
        @NotBlank String name,
        @NotBlank String iconUrl
) {
}
