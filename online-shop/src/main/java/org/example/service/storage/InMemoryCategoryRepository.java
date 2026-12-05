package org.example.service.storage;

import java.util.List;

import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;
import org.example.service.repository.CategoryRepository;

/** In-memory implementation of {@link CategoryRepository}. */
public class InMemoryCategoryRepository extends AbstractInMemoryRepository<CategoryId, Category>
        implements CategoryRepository {

    public InMemoryCategoryRepository() {
        super(Category::id);
    }

    @Override
    public List<Category> findActive() {
        return store.findAll(Category::isActive);
    }
}
