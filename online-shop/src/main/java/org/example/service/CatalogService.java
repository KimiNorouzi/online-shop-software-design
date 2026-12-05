package org.example.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductFilter;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.SearchQuery;
import org.example.model.catalog.SortOption;
import org.example.service.dto.ProductPage;
import org.example.service.dto.ReviewView;
import org.example.service.exception.NotFoundException;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.ReviewRepository;

/**
 * The read side of the store front: browsing, searching, filtering and sorting products and
 * categories. No login is needed for these operations.
 *
 * <p>Covers user stories 8 to 14 and 32. Customers only ever see active products and
 * active categories.
 */
public class CatalogService {

    private final InMemoryRepository<ProductId, Product> products;
    private final InMemoryRepository<CategoryId, Category> categories;
    private final ReviewRepository reviews;

    public CatalogService(InMemoryRepository<ProductId, Product> products,
            InMemoryRepository<CategoryId, Category> categories, ReviewRepository reviews) {
        this.products = Objects.requireNonNull(products, "products");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.reviews = Objects.requireNonNull(reviews, "reviews");
    }

    /** Returns every active product in the requested order. */
    public List<Product> listProducts(SortOption sort) {
        return products.findAll(Product::isActive).stream()
                .sorted(sort.comparator())
                .toList();
    }

    /**
     * Returns the detail page of a product.
     *
     * <p>EFFECTS: Throws NotFoundException if the product does not exist or is inactive.
     * Otherwise returns the product, its category name and the reviews that have a comment.
     */
    public ProductPage productPage(ProductId productId) {
        Product product = requireActiveProduct(productId);
        String categoryName = categories.findById(product.categoryId())
                .map(Category::name)
                .orElse("-");
        List<ReviewView> productReviews = reviews.findPublishedByProduct(productId).stream()
                .map(ReviewView::from)
                .toList();
        return new ProductPage(product, categoryName, productReviews, product.isPurchasable());
    }

    /**
     * Searches, filters and sorts active products.
     *
     * <p>EFFECTS: Throws NotFoundException if the filter names a category that does not
     * exist or is inactive. Otherwise returns the active products that match query (when
     * query is non-null) and filter, in the requested order. The result may be empty.
     */
    public List<Product> search(SearchQuery query, ProductFilter filter, SortOption sort) {
        ProductFilter conditions = filter == null ? ProductFilter.none() : filter;
        conditions.category().ifPresent(this::requireActiveCategory);
        return products.findAll(Product::isActive).stream()
                .filter(product -> query == null || query.matches(product))
                .filter(conditions::matches)
                .sorted(sort.comparator())
                .toList();
    }

    /** Returns the active categories ordered by name. */
    public List<Category> listCategories() {
        return categories.findAll(Category::isActive).stream()
                .sorted(Comparator.comparing(Category::name))
                .toList();
    }

    /**
     * Returns the active products of one category.
     *
     * <p>EFFECTS: Throws NotFoundException if the category does not exist or is inactive.
     * The result may be empty.
     */
    public List<Product> productsInCategory(CategoryId categoryId, SortOption sort) {
        requireActiveCategory(categoryId);
        return search(null, ProductFilter.none().withCategory(categoryId), sort);
    }

    /** Returns the distinct brands of active products, alphabetically. */
    public List<String> listBrands() {
        return products.findAll(Product::isActive).stream()
                .map(product -> product.details().brand())
                .distinct()
                .sorted()
                .toList();
    }

    private Product requireActiveProduct(ProductId productId) {
        return products.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product " + productId
                        + " was not found."));
    }

    private Category requireActiveCategory(CategoryId categoryId) {
        return categories.findById(categoryId)
                .filter(Category::isActive)
                .orElseThrow(() -> new NotFoundException("Category " + categoryId
                        + " was not found."));
    }
}
