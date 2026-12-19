
package com.hulkhiretech.payments.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.service.StripeWebHookProcessAsync;
import com.hulkhiretech.payments.service.interfaces.StripeWebhookService;
import com.stripe.StripeClient;
import com.stripe.model.Event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of StripeWebhookService for handling Stripe webhook events.
 */
@Slf4j
@Service
@RequiredArgsConstructor 
public class StripeWebhookServiceImpl implements StripeWebhookService {


    private final List<String> successEventTypes = List.of(
            "checkout.session.completed",
            "checkout.session.async_payment_succeeded");

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    private final StripeWebHookProcessAsync stripeWebHookProcessAsync;

    @Override
    public String processEvent(String requestBody, String stripeSignature) {
        log.info("StripeWebhookService: Stripe Signature: {}", stripeSignature);

        StripeClient stripeClient = new StripeClient(stripeApiKey);

        Event event = null;

        try {
            event = stripeClient.constructEvent(
                    requestBody, stripeSignature, webhookSecret);
        } catch (Exception e) {
            log.error("StripeWebhookService: Invalid Stripe webhook signature. Error: {}", e.getMessage());
            throw new StripeProviderException(
                    ErrorCodeEnum.STRIPE_INVALID_SIGNATURE.getErrorCode(),
                    ErrorCodeEnum.STRIPE_INVALID_SIGNATURE.getErrorMessage(),
                    HttpStatus.BAD_REQUEST
            );
        }

        log.info("StripeWebhookService: Successfully verified Stripe webhook signature. Event ID: {}, Type: {}",
                event.getId(), event.getType());

        if (!successEventTypes.contains(event.getType())) {
            log.info("StripeWebhookService: Ignoring unsupported event type: {}", event.getType());
            return "";
        }
        log.info("StripeWebhookService:Considering event for furhter processing webhook event");
//next

stripeWebHookProcessAsync.processEventAsync(event);
log.info("SripeWebhookService: Aysnchronous procesing of Stripe webHook event");
        return "Processed - from - Service";
    }
}


