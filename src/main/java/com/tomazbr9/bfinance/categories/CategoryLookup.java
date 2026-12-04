package com.tomazbr9.bfinance.categories;
import com.tomazbr9.bfinance.categories.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import java.util.UUID;
@Service
public class CategoryLookup {
    private final CategoryRepository repository;
    public CategoryLookup(CategoryRepository repository) {
        this.repository = repository;
    }

    public boolean belongsTo(UUID categoryId, UUID userId) {
        return repository.findByIdAndUserId(categoryId, userId).isPresent();
    }
}
