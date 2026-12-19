package com.hulkhiretech.payment.service.client;



import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payment.dto.HttpRequest;
import com.hulkhiretech.payment.http.HttpServiceEngine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Stripe Provider Client
 * 
 * This class handles all interactions with the Stripe payment provider.
 * It manages API calls, payment processing, and transaction management
 * through Stripe's services.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class StripeProviderClient {

    private final HttpServiceEngine httpServiceEngine;

    public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {
        log.info("Processing HTTP client call");

        ResponseEntity<String> response = httpServiceEngine.makeHttpCall(httpRequest);

        log.info("Response - {}", response.getBody());
        return response;
    }
    
}
