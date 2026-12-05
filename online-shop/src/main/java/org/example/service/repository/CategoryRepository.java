package org.example.service.repository;

import java.util.List;

import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;

/** Stores product categories. */
public interface CategoryRepository extends Repository<CategoryId, Category> {

    /** Returns the categories that customers can see, in insertion order. */
    List<Category> findActive();
}
