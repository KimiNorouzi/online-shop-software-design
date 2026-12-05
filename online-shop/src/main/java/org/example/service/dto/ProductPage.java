package org.example.service.dto;

import java.util.List;

import org.example.model.catalog.Product;

/**
 * Everything a customer sees on a product's detail page.
 *
 * @param product      the product (name, description, price, images, stock, rating)
 * @param categoryName the name of the product's category
 * @param reviews      the published reviews of other customers, newest first
 * @param purchasable  whether the product can be added to the cart right now
 */
public record ProductPage(Product product, String categoryName, List<ReviewView> reviews,
        boolean purchasable) {

    public ProductPage {
        reviews = List.copyOf(reviews);
    }
}
