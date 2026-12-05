package org.example.model.catalog;

import java.time.LocalDateTime;
import java.util.Objects;

import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.review.Rating;

/**
 * A product that the store sells.
 *
 * <p>Prices are {@link Money} and stock levels are {@link Stock}, so neither can become
 * negative. An inactive product stays in the system (past orders keep referring to it) but
 * is hidden from customers and cannot be bought.
 *
 * <p>Representation invariant: all reference fields are non-null and
 * {@code unitsSold >= 0}.
 */
public class Product {

    private final ProductId id;
    private final LocalDateTime createdAt;
    private ProductDetails details;
    private Money price;
    private Stock stock;
    private CategoryId categoryId;
    private boolean active;
    private int unitsSold;
    private RatingSummary ratings;

    private Product(ProductId id, ProductDetails details, Money price, Stock stock,
            CategoryId categoryId, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.details = Objects.requireNonNull(details, "details");
        this.price = Objects.requireNonNull(price, "price");
        this.stock = Objects.requireNonNull(stock, "stock");
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.active = true;
        this.ratings = RatingSummary.NONE;
    }

    /**
     * Creates a new, active product.
     *
     * <p>REQUIRES: all arguments are non-null.
     * EFFECTS: Returns an active product with no sales and no ratings.
     */
    public static Product create(ProductId id, ProductDetails details, Money price,
            Stock stock, CategoryId categoryId, LocalDateTime createdAt) {
        return new Product(id, details, price, stock, categoryId, createdAt);
    }

    public ProductId id() {
        return id;
    }

    public ProductDetails details() {
        return details;
    }

    public String name() {
        return details.name();
    }

    public Money price() {
        return price;
    }

    public Stock stock() {
        return stock;
    }

    public CategoryId categoryId() {
        return categoryId;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public int unitsSold() {
        return unitsSold;
    }

    public RatingSummary ratings() {
        return ratings;
    }

    public double averageRating() {
        return ratings.average();
    }

    public boolean isInStock() {
        return !stock.isEmpty();
    }

    /** Returns true if customers can currently buy this product. */
    public boolean isPurchasable() {
        return active && isInStock();
    }

    /** Returns true if the product is active and has at least {@code quantity} units. */
    public boolean canSupply(Quantity quantity) {
        return active && stock.covers(quantity);
    }

    /**
     * Replaces the editable information of the product.
     *
     * <p>REQUIRES: all arguments are non-null.
     * MODIFIES: this.
     * EFFECTS: Replaces details, price and category; stock and sales are unchanged.
     */
    public void update(ProductDetails newDetails, Money newPrice, CategoryId newCategoryId) {
        this.details = Objects.requireNonNull(newDetails, "newDetails");
        this.price = Objects.requireNonNull(newPrice, "newPrice");
        this.categoryId = Objects.requireNonNull(newCategoryId, "newCategoryId");
    }

    /**
     * Adds units to the stock.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Increases stock by quantity.
     */
    public void increaseStock(Quantity quantity) {
        stock = stock.increase(quantity);
    }

    /**
     * Removes units from the stock.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException and leaves the stock unchanged if fewer than quantity
     * units are available; otherwise decreases stock by quantity.
     */
    public void decreaseStock(Quantity quantity) {
        stock = stock.decrease(quantity);
    }

    /**
     * Sets the stock to an exact value, as done when a manager edits the product.
     *
     * <p>MODIFIES: this.
     * EFFECTS: After the call, stock() equals newStock.
     */
    public void replaceStock(Stock newStock) {
        this.stock = Objects.requireNonNull(newStock, "newStock");
    }

    /**
     * Records that a paid order bought this product.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the product is inactive or the stock does not cover
     * quantity; otherwise decreases stock and increases unitsSold by quantity.
     */
    public void recordSale(Quantity quantity) {
        if (!active) {
            throw new DomainException("Product " + name() + " is no longer available.");
        }
        decreaseStock(quantity);
        unitsSold += quantity.value();
    }

    /**
     * Adds a new customer rating to the product's summary.
     *
     * <p>MODIFIES: this.
     */
    public void addRating(Rating rating) {
        ratings = ratings.add(rating);
    }

    /**
     * Replaces an existing customer rating with a new one.
     *
     * <p>REQUIRES: previous was earlier added with addRating.
     * MODIFIES: this.
     */
    public void replaceRating(Rating previous, Rating next) {
        ratings = ratings.replace(previous, next);
    }

    /** Hides the product from customers and stops new purchases. Past orders keep it. */
    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Product product && id.equals(product.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Product[" + id + ", " + name() + "]";
    }
}
