package com.tomazbr9.bfinance.categories.application.command;

import java.util.UUID;

public record CreateCategoryCommand(
        String name,
        String iconUrl,
        UUID parentId
) {
}
