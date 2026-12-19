package com.hulkhiretech.payments.constant;

/**
 * Constants for Stripe Checkout Session API requests.
 */
public class StripeRequestConstants {

    // Checkout Session Mode
    public static final String MODE = "mode";
    public static final String MODE_PAYMENT = "payment";

    // URL Parameters
    public static final String CANCEL_URL = "cancel_url";
    public static final String SUCCESS_URL = "success_url";

    // Line Items Parameters
    public static final String LINE_ITEMS_PREFIX = "line_items";
    public static final String QUANTITY = "[quantity]";
    public static final String PRICE_DATA_CURRENCY = "[price_data][currency]";
    public static final String PRODUCT_DATA_NAME = "[price_data][product_data][name]";
    public static final String PRICE_DATA_UNIT_AMOUNT = "[price_data][unit_amount]";

    private StripeRequestConstants() {
        // Prevent instantiation
    }
}
