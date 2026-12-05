package org.example.service.repository;

import java.util.List;

import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;

/** Stores products. Products are never deleted, only deactivated. */
public interface ProductRepository extends Repository<ProductId, Product> {

    /** Returns the products that customers can see, in insertion order. */
    List<Product> findActive();
}
