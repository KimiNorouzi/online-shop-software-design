package org.example;

import org.example.cli.CartMenu;
import org.example.cli.CatalogMenu;
import org.example.cli.CheckoutMenu;
import org.example.cli.CliSession;
import org.example.cli.ConsoleIO;
import org.example.cli.CustomerMenu;
import org.example.cli.GuestMenu;
import org.example.cli.ManagerInventoryMenu;
import org.example.cli.ManagerMenu;
import org.example.cli.ManagerOrderMenu;
import org.example.cli.ManagerProductMenu;
import org.example.cli.OrderHistoryMenu;
import org.example.cli.PaymentPrompt;
import org.example.cli.ProfileMenu;
import org.example.cli.ShopCli;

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
        CustomerMenu customerMenu = new CustomerMenu(io, context.authenticator(), catalogMenu,
                cartMenu, orderHistoryMenu, profileMenu, session);
        ManagerMenu managerMenu = new ManagerMenu(io, context.authenticator(),
                new ManagerProductMenu(io, context.productAdminService(), session),
                new ManagerInventoryMenu(io, context.inventoryService(), session),
                new ManagerOrderMenu(io, context.orderService(), session), session);
        return new ShopCli(io, session, guestMenu, customerMenu, managerMenu);
    }
}
