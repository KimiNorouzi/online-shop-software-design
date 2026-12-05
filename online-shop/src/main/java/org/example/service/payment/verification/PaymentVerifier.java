package org.example.service.payment.verification;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.payment.Payment;
import org.example.service.payment.GatewayCallback;
import org.example.service.repository.ProductRepository;

/**
 * Runs the verification rules, in order, against a gateway report.
 *
 * <p>The verifier only knows the {@link PaymentVerificationRule} abstraction, so the list of
 * checks can grow without modifying this class or PaymentService.
 */
public class PaymentVerifier {

    private final List<PaymentVerificationRule> rules;

    public PaymentVerifier(List<PaymentVerificationRule> rules) {
        this.rules = List.copyOf(Objects.requireNonNull(rules, "rules"));
    }

    /** Returns the verifier with the shop's standard checks. */
    public static PaymentVerifier withDefaultRules(ProductRepository products) {
        return new PaymentVerifier(List.of(
                new GatewayApprovalRule(),
                new AmountMatchesRule(),
                new OrderPayableRule(),
                new StockAvailableRule(products)));
    }

    /**
     * Verifies a gateway report.
     *
     * <p>EFFECTS: Returns the reason of the first rule that rejects the payment, or empty if
     * every rule accepts it.
     */
    public Optional<String> findRejection(GatewayCallback callback, Payment payment,
            Order order) {
        for (PaymentVerificationRule rule : rules) {
            Optional<String> rejection = rule.check(callback, payment, order);
            if (rejection.isPresent()) {
                return rejection;
            }
        }
        return Optional.empty();
    }
}
