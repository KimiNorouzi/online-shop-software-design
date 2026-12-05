package org.example;

import java.time.Clock;

import org.example.cli.ConsoleIO;
import org.example.service.payment.SimulatedPaymentGateway;

/**
 * Entry point of the online shop.
 *
 * <p>Builds the application, loads the sample data and starts the terminal interface. Run
 * with {@code --empty} to start without sample data.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ApplicationContext context = ApplicationContext.create(Clock.systemDefaultZone(),
                new SimulatedPaymentGateway());
        boolean withSampleData = args.length == 0 || !"--empty".equals(args[0]);
        if (withSampleData) {
            SampleDataLoader.load(context);
        }
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        printBanner(io, withSampleData);
        CliAssembler.assemble(io, context).run();
    }

    private static void printBanner(ConsoleIO io, boolean withSampleData) {
        io.println("Online Shop - Software Design Principles project, phase 1 part 2");
        if (withSampleData) {
            io.println("Sample accounts:");
            io.println("  manager : " + SampleDataLoader.MANAGER_LOGIN + " / "
                    + SampleDataLoader.MANAGER_PASSWORD);
            io.println("  customer: " + SampleDataLoader.CUSTOMER_LOGIN + " / "
                    + SampleDataLoader.CUSTOMER_PASSWORD);
            io.println("  customer: " + SampleDataLoader.SECOND_CUSTOMER_LOGIN + " / "
                    + SampleDataLoader.SECOND_CUSTOMER_PASSWORD);
        }
    }
}
