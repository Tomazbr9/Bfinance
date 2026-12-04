package com.tomazbr9.bfinance.categories.domain.entity;

import java.util.UUID;

public class Category {
    private UUID id;
    private UUID userId;
    private String name;
    private String iconUrl;
    private UUID parentId;

    public static Category create(UUID userId, String name, String iconUrl, UUID parentId) {
        Category category = new Category();
        category.id = UUID.randomUUID();
        category.userId = requireId(userId, "Usuário obrigatório");
        category.name = requireName(name);
        category.iconUrl = requireIcon(iconUrl);
        category.parentId = parentId;
        return category;
    }

    public static Category restore(UUID id, UUID userId, String name, String iconUrl, UUID parentId) {
        Category category = new Category();
        category.id = requireId(id, "Identificador obrigatório");
        category.userId = requireId(userId, "Usuário obrigatório");
        category.name = requireName(name);
        category.iconUrl = requireIcon(iconUrl);
        category.parentId = parentId;
        if (id.equals(parentId)) {
            throw new IllegalArgumentException("Categoria não pode ser sua própria categoria pai");
        }
        return category;
    }

    public void updateDetails(String name, String iconUrl) {
        this.name = requireName(name);
        this.iconUrl = requireIcon(iconUrl);
    }

    private static UUID requireId(UUID id, String message) {
        if (id == null) throw new IllegalArgumentException(message);
        return id;
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nome da categoria é obrigatório");
        }
        String normalized = name.trim();
        if (normalized.length() > 50) {
            throw new IllegalArgumentException("Nome da categoria deve ter até 50 caracteres");
        }
        return normalized;
    }

    private static String requireIcon(String iconUrl) {
        if (iconUrl == null || iconUrl.isBlank()) {
            throw new IllegalArgumentException("Ícone da categoria é obrigatório");
        }
        return iconUrl.trim();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getName() { return name; }
    public String getIconUrl() { return iconUrl; }
    public UUID getParentId() { return parentId; }
}
