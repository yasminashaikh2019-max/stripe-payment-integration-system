package com.hulkhiretech.payments.service.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dto.HttpRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;
import com.hulkhiretech.payments.service.client.StripeClient;
import com.hulkhiretech.payments.service.helper.CheckOutSessionHelper;
import com.hulkhiretech.payments.service.interfaces.CheckOutSessionServices;
import com.hulkhiretech.payments.stripe.StripeCheckoutSession;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckOutSessionServiceIMPL implements CheckOutSessionServices {

    private final StripeClient stripeClient;
    
    private final CheckOutSessionHelper checkoutSessionHelper;

    @Override
    public CheckoutSessionRes createSession(CheckoutSessionRequest request) {
        log.info("CheckoutSessionService: Processing create session request");
        log.info("CheckoutSessionService: Request details - {}", request);

        HttpRequest httpRequest = checkoutSessionHelper.prepareHttpRequest(request);

        ResponseEntity<String> httpResponse = stripeClient.makeHttpCall(httpRequest);
        log.info("CheckoutSessionService: HTTP response received with httpResponse: {}", httpResponse);

        StripeCheckoutSession stripeCheckoutSession = checkoutSessionHelper.processHttpResponse(httpResponse);
        log.info("CheckoutSessionService: StripeCheckoutSession object created with id: {}, url: {}", 
                stripeCheckoutSession.getId(), stripeCheckoutSession.getUrl());

        CheckoutSessionRes response = new CheckoutSessionRes();
        response.setProviderReference(stripeCheckoutSession.getId());
        response.setHostedPageUrl(stripeCheckoutSession.getUrl());
        
        log.info("CheckoutSessionService: CheckoutSessionRes object created with providerReference: {}, hostedPageUrl: {}",
                response.getProviderReference(), response.getHostedPageUrl());
        return response;
    }

    
}
