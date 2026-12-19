package com.hulkhiretech.payments.stripe;


import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class StripeCheckoutSession {
    private String id;
    private String url;

    @JsonProperty("payment_status")
    private String paymentStatus;
}
