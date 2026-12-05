package org.example;

import java.util.List;
import java.util.Map;

import org.example.cli.CartMenu;
import org.example.cli.CatalogMenu;
import org.example.cli.CheckoutMenu;
import org.example.cli.CliSession;
import org.example.cli.ConsoleIO;
import org.example.cli.GuestMenu;
import org.example.cli.MainMenu;
import org.example.cli.ManagerInventoryMenu;
import org.example.cli.ManagerOrderMenu;
import org.example.cli.ManagerProductMenu;
import org.example.cli.MenuOption;
import org.example.cli.OrderHistoryMenu;
import org.example.cli.PaymentPrompt;
import org.example.cli.ProfileMenu;
import org.example.cli.ShopCli;
import org.example.model.user.Role;

/** Builds the terminal interface on top of the services of an {@link ApplicationContext}. */
public final class CliAssembler {

    private CliAssembler() {
    }

    /** Returns a ready-to-run CLI that talks to the services of {@code context}. */
    public static ShopCli assemble(ConsoleIO io, ApplicationContext context) {
        CliSession session = new CliSession();
        CatalogMenu catalogMenu = new CatalogMenu(io, context.catalogService(),
                context.cartService(), context.reviewService(), session);
        ProfileMenu profileMenu = new ProfileMenu(io, context.profileService(), session);
        PaymentPrompt paymentPrompt =
                new PaymentPrompt(io, context.paymentService(), session);
        CheckoutMenu checkoutMenu = new CheckoutMenu(io, context.checkoutService(),
                context.profileService(), profileMenu, paymentPrompt, session);
        CartMenu cartMenu = new CartMenu(io, context.cartService(), checkoutMenu, session);
        OrderHistoryMenu orderHistoryMenu = new OrderHistoryMenu(io, context.orderService(),
                context.paymentService(), paymentPrompt, session);

        GuestMenu guestMenu = new GuestMenu(io, context.registrationService(),
                context.passwordRecoveryService(),
                context.authenticator(), context.profileService(), context.sentNotifications(),
                catalogMenu, session);
        MainMenu customerMenu = new MainMenu(io, context.authenticator(), session,
                () -> "Hello, " + session.displayName(), List.of(
                        new MenuOption("Store", catalogMenu::run),
                        new MenuOption("My cart", cartMenu::run),
                        new MenuOption("My orders", orderHistoryMenu::run),
                        new MenuOption("My profile and addresses", profileMenu::run)));
        ManagerProductMenu productMenu =
                new ManagerProductMenu(io, context.productAdminService(), session);
        ManagerInventoryMenu inventoryMenu =
                new ManagerInventoryMenu(io, context.inventoryService(), session);
        ManagerOrderMenu orderMenu = new ManagerOrderMenu(io, context.orderService(), session);
        MainMenu managerMenu = new MainMenu(io, context.authenticator(), session,
                () -> "Management panel - " + session.displayName(), List.of(
                        new MenuOption("Products and categories", productMenu::run),
                        new MenuOption("Inventory", inventoryMenu::run),
                        new MenuOption("Orders", orderMenu::run)));
        return new ShopCli(io, session, guestMenu,
                Map.of(Role.CUSTOMER, customerMenu, Role.MANAGER, managerMenu));
    }
}
