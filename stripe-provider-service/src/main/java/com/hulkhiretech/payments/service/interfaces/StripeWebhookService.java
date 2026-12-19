package com.hulkhiretech.payments.service.interfaces;

public interface StripeWebhookService {

    String processEvent(String requestBody, String stripeSignature);
}
