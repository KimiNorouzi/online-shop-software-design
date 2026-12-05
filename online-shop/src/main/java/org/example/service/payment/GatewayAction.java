package org.example.service.payment;

/** What the customer does on the (simulated) gateway page. */
public enum GatewayAction {
    /** The customer confirms the payment and the bank accepts it. */
    CONFIRM,
    /** The customer cancels on the gateway page. */
    CANCEL,
    /** The customer confirms but the bank declines (for example insufficient balance). */
    DECLINED_BY_BANK
}
