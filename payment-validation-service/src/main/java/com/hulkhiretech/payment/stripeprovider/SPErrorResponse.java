package com.hulkhiretech.payment.stripeprovider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stripe Provider Error Response
 * 
 * This class represents an error response received from the Stripe provider
 * when a payment operation fails.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SPErrorResponse {

    private String errorCode;
    private String errorMessage;

}
