package com.tomazbr9.bfinance.categories.application.exception;

public class CategoryHasChildrenException extends RuntimeException {
    public CategoryHasChildrenException() {
        super("Não é possível excluir categoria que possui subcategorias");
    }
}
