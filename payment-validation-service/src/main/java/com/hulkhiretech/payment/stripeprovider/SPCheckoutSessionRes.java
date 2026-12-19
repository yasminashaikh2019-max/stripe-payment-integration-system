package com.hulkhiretech.payment.stripeprovider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stripe Provider Checkout Session Response
 * 
 * This class represents the response received from Stripe provider
 * after creating a checkout session for payment processing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SPCheckoutSessionRes {

    private String providerReference;
    private String hostedPageUrl;

}
