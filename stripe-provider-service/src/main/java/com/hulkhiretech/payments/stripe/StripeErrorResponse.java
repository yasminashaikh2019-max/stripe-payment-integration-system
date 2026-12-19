package com.hulkhiretech.payments.stripe;

import lombok.Data;

@Data
public class StripeErrorResponse {

    private StripeError error;

    @Data
    public static class StripeError {
        private String code;
        private String message;
        private String param;
        private String type;
    }
}