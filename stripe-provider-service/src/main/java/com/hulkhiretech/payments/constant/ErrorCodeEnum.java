package com.hulkhiretech.payments.constant;

import lombok.Getter;

@Getter 
public enum ErrorCodeEnum {
    GENERIC_ERROR("30000", "Something went wrong. Please try again later."),
    HTTP_SERVICE_ERROR("30001", "External service call failed. Please try again later."),
    INVALID_CHECKOUT_SESSION_RESPONSE("30002", "Invalid checkout session response. Missing required fields."),
    STRIPE_ERROR("30003", "<Dynamically prepare error message from Stripe Response>"), 
    STRIPE_INVALID_SIGNATURE("","");

    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}