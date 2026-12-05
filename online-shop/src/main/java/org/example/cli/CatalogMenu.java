package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.example.model.catalog.Category;
import org.example.model.catalog.PriceRange;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductFilter;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.SearchQuery;
import org.example.model.catalog.SortOption;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.review.Rating;
import org.example.model.review.ReviewText;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.ReviewService;
import org.example.service.dto.CartView;
import org.example.service.dto.ProductPage;
import org.example.service.dto.ReviewView;

/**
 * The store front: product lists, search, filters, sorting, categories and product pages.
 *
 * <p>Guests can browse; logged-in customers can also add to the cart and review products.
 */
public class CatalogMenu extends Menu {

    private final CatalogService catalog;
    private final CartService carts;
    private final ReviewService reviews;
    private final CliSession session;

    public CatalogMenu(ConsoleIO io, CatalogService catalog, CartService carts,
            ReviewService reviews, CliSession session) {
        super(io);
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.carts = Objects.requireNonNull(carts, "carts");
        this.reviews = Objects.requireNonNull(reviews, "reviews");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the store menu until the user goes back. */
    public void run() {
        while (true) {
            int choice = io.choose("Store", List.of("All products", "Search, filter and sort",
                    "Browse categories", "Open a product by id"), "Back");
            switch (choice) {
                case 1 -> attempt(this::listAllProducts);
                case 2 -> attempt(this::searchProducts);
                case 3 -> attempt(this::browseCategories);
                case 4 -> attempt(this::openProductById);
                default -> {
                    return;
                }
            }
        }
    }

    private void openProductById() {
        openProduct(io.read("Product id", InputParsers::productId));
    }

    private void listAllProducts() {
        showAndOpen(catalog.listProducts(chooseSort()), "The store has no products yet.");
    }

    private void searchProducts() {
        SearchQuery query = io.readOptional("Search text (max 100 characters)",
                SearchQuery::new);
        ProductFilter filter = readFilter();
        SortOption sort = chooseSort();
        showAndOpen(catalog.search(query, filter, sort), "No products match your search.");
    }

    private ProductFilter readFilter() {
        ProductFilter filter = ProductFilter.none();
        if (!io.confirm("Add filters?")) {
            return filter;
        }
        Category category = chooseCategory("Filter by category");
        if (category != null) {
            filter = filter.withCategory(category.id());
        }
        filter = filter.withPriceRange(readPriceRange());
        io.println("Brands: " + String.join(", ", catalog.listBrands()));
        filter = filter.withBrand(io.readLine("Brand (leave empty for any brand)"));
        filter = filter.withMinRating(io.readOptional("Minimum rating 1-5",
                text -> new Rating(Integer.parseInt(text))));
        return filter.onlyInStock(io.confirm("Only products in stock?"));
    }

    private PriceRange readPriceRange() {
        while (true) {
            Money min = io.readOptional("Minimum price (Toman)", InputParsers::money);
            Money max = io.readOptional("Maximum price (Toman)", InputParsers::money);
            try {
                return new PriceRange(min, max);
            } catch (DomainException e) {
                io.error(e.getMessage());
            }
        }
    }

    private SortOption chooseSort() {
        List<String> labels = Arrays.stream(SortOption.values())
                .map(option -> option.name().replace('_', ' ').toLowerCase(Locale.ROOT))
                .toList();
        int choice = io.choose("Sort by", labels, "Default (newest)");
        return choice == 0 ? SortOption.NEWEST : SortOption.values()[choice - 1];
    }

    private void browseCategories() {
        Category category = chooseCategory("Categories");
        if (category == null) {
            return;
        }
        List<Product> products = catalog.productsInCategory(category.id(), chooseSort());
        io.title(category.name());
        showAndOpen(products, "This category has no products yet.");
    }

    private Category chooseCategory(String heading) {
        List<Category> categories = catalog.listCategories();
        if (categories.isEmpty()) {
            io.println("There are no categories yet.");
            return null;
        }
        List<String> names = categories.stream().map(Category::name).toList();
        int choice = io.choose(heading, names, "None / back");
        return choice == 0 ? null : categories.get(choice - 1);
    }

    private void showAndOpen(List<Product> products, String emptyMessage) {
        if (products.isEmpty()) {
            io.println(emptyMessage);
            return;
        }
        io.rule();
        products.forEach(product -> io.println(ConsoleFormatter.productRow(product)));
        io.rule();
        ProductId productId = io.readOptional("Product id to open", InputParsers::productId);
        if (productId != null) {
            openProduct(productId);
        }
    }

    private void openProduct(ProductId productId) {
        while (true) {
            ProductPage page = catalog.productPage(productId);
            printProductPage(page);
            if (!session.isLoggedIn() || session.isManager()) {
                io.println("Log in as a customer to buy or review this product.");
                return;
            }
            int choice = io.choose("Product actions",
                    List.of("Add to cart", "Rate this product", "Write a comment"), "Back");
            switch (choice) {
                case 1 -> attempt(() -> addToCart(page));
                case 2 -> attempt(() -> rate(productId));
                case 3 -> attempt(() -> comment(productId));
                default -> {
                    return;
                }
            }
        }
    }

    private void printProductPage(ProductPage page) {
        Product product = page.product();
        io.title(product.name());
        io.println("Brand:       " + product.details().brand());
        io.println("Category:    " + page.categoryName());
        io.println("Price:       " + ConsoleFormatter.money(product.price()));
        io.println("Stock:       " + product.stock().units() + " unit(s)");
        io.println("Rating:      " + ConsoleFormatter.rating(product));
        io.println("Description: " + product.details().description());
        io.println("Images:      " + String.join(", ", product.details().imageUrls()));
        if (!page.purchasable()) {
            io.println("This product cannot be bought right now (out of stock).");
        }
        io.println("Reviews:");
        if (page.reviews().isEmpty()) {
            io.println("  No reviews yet.");
        }
        for (ReviewView review : page.reviews()) {
            io.println("  - " + ConsoleFormatter.review(review));
        }
    }

    private void addToCart(ProductPage page) {
        Quantity quantity = io.read("Quantity", InputParsers::quantity);
        CartView cart = carts.addToCart(session.requireToken(), page.product().id(), quantity);
        io.success("Added. Your cart now has " + cart.unitCount() + " item(s), total "
                + ConsoleFormatter.money(cart.total()) + ".");
    }

    private void rate(ProductId productId) {
        Rating rating = io.read("Your rating (1-5)", text -> new Rating(Integer.parseInt(text)));
        reviews.rateProduct(session.requireToken(), productId, rating);
        io.success("Thank you, your rating was saved.");
    }

    private void comment(ProductId productId) {
        ReviewText text = io.read("Your comment (max 500 characters)", ReviewText::new);
        reviews.commentOnProduct(session.requireToken(), productId, text);
        io.success("Thank you, your comment was published.");
    }
}
