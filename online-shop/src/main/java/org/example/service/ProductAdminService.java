package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductDetails;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.Stock;
import org.example.model.catalog.StockChange;
import org.example.model.catalog.StockChangeReason;
import org.example.model.common.Money;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.service.exception.NotFoundException;
import org.example.service.storage.IdGenerator;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.StockChangeLog;

/**
 * The product part of the management panel: categories and products.
 *
 * <p>Covers user stories 33 (create product), 34 (edit product) and 35 (deactivate product).
 * Products are never deleted, so past orders always keep their data.
 */
public class ProductAdminService {

    private final AuthService auth;
    private final InMemoryRepository<ProductId, Product> products;
    private final InMemoryRepository<CategoryId, Category> categories;
    private final StockChangeLog stockLog;
    private final IdGenerator ids;
    private final Clock clock;

    public ProductAdminService(AuthService auth, InMemoryRepository<ProductId, Product> products,
            InMemoryRepository<CategoryId, Category> categories, StockChangeLog stockLog,
            IdGenerator ids, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.products = Objects.requireNonNull(products, "products");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.stockLog = Objects.requireNonNull(stockLog, "stockLog");
        this.ids = Objects.requireNonNull(ids, "ids");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Creates a category.
     *
     * <p>EFFECTS: Throws AccessDeniedException for non-managers and DomainException if the
     * name is empty. Otherwise stores and returns an active category.
     */
    public Category createCategory(SessionToken managerToken, String name, String description) {
        auth.requireManager(managerToken);
        Category category = new Category(new CategoryId(ids.next("C")), name, description);
        return categories.save(category);
    }

    /** Returns every category, including inactive ones, ordered by name. */
    public List<Category> listAllCategories(SessionToken managerToken) {
        auth.requireManager(managerToken);
        return categories.findAll().stream()
                .sorted(Comparator.comparing(Category::name))
                .toList();
    }

    /** Returns every product, including inactive ones, ordered by id. */
    public List<Product> listAllProducts(SessionToken managerToken) {
        auth.requireManager(managerToken);
        return products.findAll().stream()
                .sorted(Comparator.comparing(product -> product.id().value()))
                .toList();
    }

    /**
     * Returns one product, active or not.
     *
     * <p>EFFECTS: Throws AccessDeniedException for non-managers and NotFoundException if the
     * product does not exist.
     */
    public Product findProduct(SessionToken managerToken, ProductId productId) {
        auth.requireManager(managerToken);
        return requireProduct(productId);
    }

    /**
     * Creates a product and shows it in the store.
     *
     * <p>MODIFIES: the product store and the stock log.
     * EFFECTS: Throws AccessDeniedException for non-managers and NotFoundException if the
     * category does not exist. Name, price and stock rules are guaranteed by their types.
     * Otherwise stores an active product, logs its initial stock and returns it.
     */
    public Product createProduct(SessionToken managerToken, ProductDetails details,
            Money price, Stock initialStock, CategoryId categoryId) {
        User manager = auth.requireManager(managerToken);
        requireCategory(categoryId);
        Product product = Product.create(new ProductId(ids.next("P")), details, price,
                initialStock, categoryId, now());
        products.save(product);
        stockLog.record(new StockChange(product.id(), Stock.EMPTY, initialStock,
                StockChangeReason.INITIAL_STOCK, manager.id(), now()));
        return product;
    }

    /**
     * Edits a product.
     *
     * <p>MODIFIES: the product and, if the stock changes, the stock log.
     * EFFECTS: Throws AccessDeniedException for non-managers and NotFoundException if the
     * product or category does not exist. Otherwise replaces details, price, category and
     * stock, logs a stock change if the stock differs, and returns the product.
     */
    public Product editProduct(SessionToken managerToken, ProductId productId,
            ProductDetails details, Money price, CategoryId categoryId, Stock stock) {
        User manager = auth.requireManager(managerToken);
        Product product = requireProduct(productId);
        requireCategory(categoryId);
        Stock before = product.stock();
        product.update(details, price, categoryId);
        if (!before.equals(stock)) {
            product.replaceStock(stock);
            stockLog.record(new StockChange(productId, before, stock,
                    StockChangeReason.MANUAL_EDIT, manager.id(), now()));
        }
        return product;
    }

    /**
     * Deactivates a product.
     *
     * <p>MODIFIES: the product.
     * EFFECTS: Afterwards the product is hidden from customers and cannot be added to a cart
     * or paid for. Existing orders that contain it are not changed.
     */
    public Product deactivateProduct(SessionToken managerToken, ProductId productId) {
        auth.requireManager(managerToken);
        Product product = requireProduct(productId);
        product.deactivate();
        return product;
    }

    /** Makes a deactivated product visible and purchasable again. */
    public Product activateProduct(SessionToken managerToken, ProductId productId) {
        auth.requireManager(managerToken);
        Product product = requireProduct(productId);
        product.activate();
        return product;
    }

    private Product requireProduct(ProductId productId) {
        return products.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product " + productId
                        + " was not found."));
    }

    private void requireCategory(CategoryId categoryId) {
        if (categoryId == null || !categories.existsById(categoryId)) {
            throw new NotFoundException("Category " + categoryId + " was not found.");
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
