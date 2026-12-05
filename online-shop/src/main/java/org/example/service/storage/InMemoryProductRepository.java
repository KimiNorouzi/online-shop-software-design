package org.example.service.storage;

import java.util.List;

import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.service.repository.ProductRepository;

/** In-memory implementation of {@link ProductRepository}. */
public class InMemoryProductRepository extends AbstractInMemoryRepository<ProductId, Product>
        implements ProductRepository {

    public InMemoryProductRepository() {
        super(Product::id);
    }

    @Override
    public List<Product> findActive() {
        return store.findAll(Product::isActive);
    }
}
