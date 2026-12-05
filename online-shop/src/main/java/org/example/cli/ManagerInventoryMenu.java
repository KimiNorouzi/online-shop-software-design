package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.StockChange;
import org.example.service.InventoryService;

/** The warehouse section of the management panel. */
public class ManagerInventoryMenu extends Menu {

    private final InventoryService inventory;
    private final CliSession session;

    public ManagerInventoryMenu(ConsoleIO io, InventoryService inventory, CliSession session) {
        super(io);
        this.inventory = Objects.requireNonNull(inventory, "inventory");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the inventory menu until the manager goes back. */
    public void run() {
        while (true) {
            int choice = io.choose("Inventory", List.of("Stock overview",
                    "Increase or decrease stock", "Stock history of a product"), "Back");
            switch (choice) {
                case 1 -> attempt(this::showOverview);
                case 2 -> attempt(this::adjustStock);
                case 3 -> attempt(this::showHistory);
                default -> {
                    return;
                }
            }
        }
    }

    private void showOverview() {
        io.title("Stock overview");
        for (Product product : inventory.stockOverview(session.requireToken())) {
            io.println(ConsoleFormatter.managedProductRow(product));
        }
    }

    private void adjustStock() {
        ProductId productId = io.read("Product id", InputParsers::productId);
        int delta = io.read("Change (e.g. 5 to add, -2 to remove)",
                text -> Integer.parseInt(text.replace("+", "").trim()));
        Product product = inventory.adjustStock(session.requireToken(), productId, delta);
        io.success("Stock of " + product.name() + " is now " + product.stock().units() + ".");
    }

    private void showHistory() {
        ProductId productId = io.read("Product id", InputParsers::productId);
        List<StockChange> history = inventory.stockHistory(session.requireToken(), productId);
        io.title("Stock history of " + productId);
        if (history.isEmpty()) {
            io.println("No stock changes recorded.");
        }
        history.forEach(change -> io.println(ConsoleFormatter.stockChange(change)));
    }
}
