package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductDetails;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.Stock;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.service.ProductAdminService;

/** The product and category section of the management panel. */
public class ManagerProductMenu extends Menu {

    private final ProductAdminService admin;
    private final CliSession session;

    public ManagerProductMenu(ConsoleIO io, ProductAdminService admin, CliSession session) {
        super(io);
        this.admin = Objects.requireNonNull(admin, "admin");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the product management menu until the manager goes back. */
    public void run() {
        while (true) {
            int choice = io.choose("Products and categories", List.of("List all products",
                    "Create a product", "Edit a product", "Deactivate a product",
                    "Reactivate a product", "List categories", "Create a category"), "Back");
            switch (choice) {
                case 1 -> attempt(this::listProducts);
                case 2 -> attempt(this::createProduct);
                case 3 -> attempt(this::editProduct);
                case 4 -> attempt(this::deactivateProduct);
                case 5 -> attempt(this::activateProduct);
                case 6 -> attempt(this::listCategories);
                case 7 -> attempt(this::createCategory);
                default -> {
                    return;
                }
            }
        }
    }

    private void listProducts() {
        io.title("All products");
        admin.listAllProducts(session.requireToken())
                .forEach(product -> io.println(ConsoleFormatter.managedProductRow(product)));
    }

    private void createProduct() {
        io.title("New product");
        ProductDetails details = readDetails(null);
        Money price = io.read("Price (Toman, not negative)", InputParsers::money);
        Stock stock = io.read("Initial stock (not negative)",
                text -> new Stock(Integer.parseInt(text.trim())));
        CategoryId categoryId = chooseCategory();
        Product product = admin.createProduct(session.requireToken(), details, price, stock,
                categoryId);
        io.success("Product " + product.id() + " was created and is now visible in the store.");
    }

    private void editProduct() {
        listProducts();
        ProductId productId = io.read("Product id to edit", InputParsers::productId);
        Product current = admin.findProduct(session.requireToken(), productId);
        io.println("Press Enter to keep the current value.");
        ProductDetails details = readDetails(current.details());
        Money price = keepOr(io.readOptional("Price [" + current.price() + "]",
                InputParsers::money), current.price());
        Stock stock = keepOr(io.readOptional("Stock [" + current.stock() + "]",
                text -> new Stock(Integer.parseInt(text.trim()))), current.stock());
        CategoryId categoryId = io.confirm("Change the category?")
                ? chooseCategory()
                : current.categoryId();
        admin.editProduct(session.requireToken(), productId, details, price, categoryId, stock);
        io.success("Product " + productId + " was updated.");
    }

    private ProductDetails readDetails(ProductDetails current) {
        while (true) {
            String name = ask("Name", current == null ? null : current.name());
            String brand = ask("Brand", current == null ? null : current.brand());
            String description = ask("Description",
                    current == null ? null : current.description());
            String images = ask("Image URLs, comma separated",
                    current == null ? null : String.join(",", current.imageUrls()));
            List<String> imageUrls = Arrays.stream(images.split(","))
                    .map(String::trim)
                    .filter(url -> !url.isEmpty())
                    .toList();
            try {
                return new ProductDetails(name, description, brand, imageUrls);
            } catch (DomainException e) {
                io.error(e.getMessage());
            }
        }
    }

    private String ask(String label, String currentValue) {
        if (currentValue == null) {
            return io.readLine(label);
        }
        String typed = io.readLine(label + " [" + currentValue + "]");
        return typed.isEmpty() ? currentValue : typed;
    }

    private CategoryId chooseCategory() {
        List<Category> categories = admin.listAllCategories(session.requireToken());
        if (categories.isEmpty()) {
            throw new DomainException("Create a category first.");
        }
        List<String> names = categories.stream()
                .map(category -> category.name() + (category.isActive() ? "" : " (inactive)"))
                .toList();
        int choice = 0;
        while (choice == 0) {
            choice = io.choose("Category (required)", names, "(a category is required)");
        }
        return categories.get(choice - 1).id();
    }

    private void deactivateProduct() {
        ProductId productId = io.read("Product id to deactivate", InputParsers::productId);
        admin.deactivateProduct(session.requireToken(), productId);
        io.success("Product " + productId + " is hidden and cannot be bought. "
                + "Past orders are unchanged.");
    }

    private void activateProduct() {
        ProductId productId = io.read("Product id to reactivate", InputParsers::productId);
        admin.activateProduct(session.requireToken(), productId);
        io.success("Product " + productId + " is active again.");
    }

    private void listCategories() {
        io.title("Categories");
        for (Category category : admin.listAllCategories(session.requireToken())) {
            io.println(category.id() + "  " + category.name()
                    + (category.isActive() ? "" : " (inactive)") + "  - "
                    + category.description());
        }
    }

    private void createCategory() {
        String name = io.readRequired("Category name");
        String description = io.readLine("Description (optional)");
        Category category = admin.createCategory(session.requireToken(), name, description);
        io.success("Category " + category.id() + " was created.");
    }

    private static <T> T keepOr(T typed, T current) {
        return typed == null ? current : typed;
    }
}
