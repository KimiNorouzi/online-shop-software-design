package org.example;

import java.util.List;
import java.util.Locale;

import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductDetails;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.Stock;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.order.Order;
import org.example.model.review.Rating;
import org.example.model.review.ReviewText;
import org.example.model.user.AddressDetails;
import org.example.model.user.PhoneNumber;
import org.example.model.user.PostalCode;
import org.example.model.user.SessionToken;
import org.example.service.dto.RegistrationRequest;
import org.example.service.payment.GatewayAction;

/**
 * Fills a new application with demonstration data, using only the public services.
 *
 * <p>Because the data is created through the same use cases a real user would run, the
 * sample data also respects every business rule.
 */
public final class SampleDataLoader {

    public static final String MANAGER_LOGIN = "admin@shop.ir";
    public static final String MANAGER_PASSWORD = "Admin1234";
    public static final String CUSTOMER_LOGIN = "kimia@example.com";
    public static final String CUSTOMER_PASSWORD = "Kimia1234";
    public static final String SECOND_CUSTOMER_LOGIN = "09121112233";
    public static final String SECOND_CUSTOMER_PASSWORD = "Rozhan1234";

    private final ApplicationContext context;

    private SampleDataLoader(ApplicationContext context) {
        this.context = context;
    }

    /** Loads the sample accounts, catalogue, orders and reviews into {@code context}. */
    public static void load(ApplicationContext context) {
        new SampleDataLoader(context).loadAll();
    }

    private void loadAll() {
        context.registrationService().createManager(new RegistrationRequest(
                "Store Manager", MANAGER_LOGIN, "", MANAGER_PASSWORD));
        context.registrationService().register(new RegistrationRequest(
                "Kimia Norouzi", CUSTOMER_LOGIN, "09120001122", CUSTOMER_PASSWORD));
        context.registrationService().register(new RegistrationRequest(
                "Rozhan Vasef", "", SECOND_CUSTOMER_LOGIN, SECOND_CUSTOMER_PASSWORD));

        SessionToken manager = login(MANAGER_LOGIN, MANAGER_PASSWORD);
        Catalogue catalogue = createCatalogue(manager);
        context.authenticator().logout(manager);

        buyAndReview(CUSTOMER_LOGIN, CUSTOMER_PASSWORD, catalogue.cleanCode(), 5,
                "Clear examples and very practical advice.");
        buyAndReview(SECOND_CUSTOMER_LOGIN, SECOND_CUSTOMER_PASSWORD, catalogue.laptop(), 4,
                "Light and fast; the battery could be better.");
    }

    private Catalogue createCatalogue(SessionToken manager) {
        CategoryId laptops = category(manager, "Laptops", "Portable computers");
        CategoryId phones = category(manager, "Mobile Phones", "Smartphones");
        CategoryId books = category(manager, "Books", "Printed books");
        CategoryId audio = category(manager, "Headphones", "Headphones and earbuds");

        ProductId laptop = product(manager, laptops, "Lenovo IdeaPad Slim 5", "Lenovo",
                "14-inch laptop, 16 GB RAM, 512 GB SSD", 48_500_000, 7);
        product(manager, laptops, "ASUS Vivobook 15", "ASUS",
                "15.6-inch laptop, 8 GB RAM, 512 GB SSD", 36_900_000, 4);
        product(manager, laptops, "Apple MacBook Air M3", "Apple",
                "13-inch laptop with Apple M3 chip", 89_000_000, 2);
        product(manager, phones, "Samsung Galaxy A55", "Samsung",
                "6.6-inch phone, 256 GB storage", 24_800_000, 10);
        product(manager, phones, "Xiaomi Redmi Note 13", "Xiaomi",
                "6.67-inch phone, 128 GB storage", 14_200_000, 0);
        ProductId cleanCode = product(manager, books, "Clean Code", "Prentice Hall",
                "A handbook of agile software craftsmanship", 1_450_000, 20);
        product(manager, books, "Refactoring", "Addison-Wesley",
                "Improving the design of existing code", 1_600_000, 12);
        product(manager, audio, "Sony WH-1000XM5", "Sony",
                "Wireless noise-cancelling headphones", 21_000_000, 5);
        product(manager, audio, "Anker Soundcore Q30", "Anker",
                "Wireless headphones with hybrid noise cancelling", 4_300_000, 9);
        ProductId retired = product(manager, phones, "Nokia 105 (2019)", "Nokia",
                "Discontinued basic phone", 1_200_000, 3);
        context.productAdminService().deactivateProduct(manager, retired);
        return new Catalogue(laptop, cleanCode);
    }

    private void buyAndReview(String login, String password, ProductId productId, int stars,
            String comment) {
        SessionToken customer = login(login, password);
        String recipient = context.profileService().viewProfile(customer).fullName();
        context.profileService().addAddress(customer, sampleAddress(recipient), true);
        context.cartService().addToCart(customer, productId, Quantity.ONE);
        context.checkoutService().startCheckout(customer);
        Order order = context.checkoutService().placeOrder(customer);
        context.paymentService().payOrder(customer, order.id(), GatewayAction.CONFIRM);
        context.reviewService().rateProduct(customer, productId, new Rating(stars));
        context.reviewService().commentOnProduct(customer, productId, new ReviewText(comment));
        context.authenticator().logout(customer);
    }

    private SessionToken login(String login, String password) {
        return context.authenticator().login(login, password).token();
    }

    private CategoryId category(SessionToken manager, String name, String description) {
        Category category =
                context.productAdminService().createCategory(manager, name, description);
        return category.id();
    }

    private ProductId product(SessionToken manager, CategoryId categoryId, String name,
            String brand, String description, long price, int stock) {
        ProductDetails details = new ProductDetails(name, description, brand,
                List.of("https://img.example.com/" + name.toLowerCase(Locale.ROOT).replace(' ', '-')
                        + ".jpg"));
        Product product = context.productAdminService().createProduct(manager, details,
                Money.of(price), new Stock(stock), categoryId);
        return product.id();
    }

    private static AddressDetails sampleAddress(String recipient) {
        return new AddressDetails("Home", recipient, new PhoneNumber("09120001122"),
                "Iran", "Tehran", "No. 12, Hafez St., Unit 3", new PostalCode("1591634311"));
    }

    private record Catalogue(ProductId laptop, ProductId cleanCode) {
    }
}
