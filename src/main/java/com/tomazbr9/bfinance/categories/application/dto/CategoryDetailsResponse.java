package com.tomazbr9.bfinance.categories.application.dto;

import java.util.UUID;

public record CategoryDetailsResponse(UUID id, String name, String iconUrl, UUID parentId) {
}
