package com.hulkhiretech.payment.service.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payment.constant.Constant;
import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.dto.HttpRequest;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentReq;
import com.hulkhiretech.payment.service.client.StripeProviderClient;
import com.hulkhiretech.payment.stripeprovider.CheckoutSessionRequest;
import com.hulkhiretech.payment.stripeprovider.SPCheckoutSessionRes;
import com.hulkhiretech.payment.stripeprovider.SPErrorResponse;
import com.hulkhiretech.payment.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Stripe Provider Helper
 * 
 * This helper class handles Stripe payment provider integration.
 * It manages communication with the Stripe microservice for processing
 * payments.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StripeProviderHelper {

    private final StripeProviderClient stripeProviderClient;

    @Value("${stripeprovider.createsession.api.url}")
    private String url;

    private final JsonUtil jsonUtil;

    public HttpRequest prepareHttpRequest(PaymentReq request) {
        log.info("CheckoutSessionHelper: Preparing HTTP request for checkout session request: {}",
                request);

        HttpHeaders usecaseHeaders = new HttpHeaders();
        usecaseHeaders.setContentType(MediaType.APPLICATION_JSON);
        log.info("CheckoutSessionHelper: HTTP headers configured with basic auth and content type");

        CheckoutSessionRequest formData = new CheckoutSessionRequest();
        
        // Populate CheckoutSessionRequest from PaymentReq
        PaymentReq.Payment payment = request.getPayment();
        
        if (payment != null) {
            formData.setCancelUrl(payment.getCancelUrl());
            formData.setSuccessUrl(payment.getSuccessUrl());
            
            // Convert PaymentReq LineItems to CheckoutSessionRequest LineItems
            List<CheckoutSessionRequest.LineItem> convertedLineItems = convertLineItems(payment.getLineItems());
            formData.setLineItems(convertedLineItems);
            
            log.info("CheckoutSessionHelper: CheckoutSessionRequest populated with payment details - " +
                    "cancelUrl: {}, successUrl: {}, lineItems count: {}", 
                    payment.getCancelUrl(), 
                    payment.getSuccessUrl(),
                    convertedLineItems != null ? convertedLineItems.size() : 0);
        } else {
            log.warn("CheckoutSessionHelper: Payment object is null in PaymentReq");
        }

        // Create HttpRequest object
        HttpRequest httpRequest = new HttpRequest();
        httpRequest.setMethod(HttpMethod.POST);
        httpRequest.setUrl(url);
        httpRequest.setHeaders(usecaseHeaders);
        
        // Convert CheckoutSessionRequest to JSON string using JsonUtil
        String formDataJson = jsonUtil.convertObjectToJson(formData);
        httpRequest.setReqBody(formDataJson);

        log.info("CheckoutSessionHelper: HTTP request object created and configured httpRequest: {}",
                httpRequest);
        return httpRequest;
    }

    /**
     * Convert LineItems from PaymentReq to CheckoutSessionRequest
     * 
     * @param paymentLineItems list of line items from PaymentReq
     * @return list of line items for CheckoutSessionRequest
     */
    private List<CheckoutSessionRequest.LineItem> convertLineItems(List<PaymentReq.LineItem> paymentLineItems) {
        if (paymentLineItems == null || paymentLineItems.isEmpty()) {
            log.debug("No line items to convert");
            return new ArrayList<>();
        }

        return paymentLineItems.stream()
                .map(paymentItem -> {
                    CheckoutSessionRequest.LineItem sessionItem = new CheckoutSessionRequest.LineItem();
                    sessionItem.setQuantity(paymentItem.getQuantity());
                    sessionItem.setCurrency(paymentItem.getCurrency());
                    sessionItem.setProductName(paymentItem.getProductName());
                    sessionItem.setUnitAmount(paymentItem.getUnitAmount());
                    return sessionItem;
                })
                .collect(Collectors.toList());
    }

    public SPCheckoutSessionRes processHttpResponse(ResponseEntity<String> httpResponse) {
        log.info("CheckoutSessionHelper: Preparing HTTP response for checkout session creation httpResponse: {}",
                httpResponse);

        if (httpResponse.getStatusCode().is2xxSuccessful()) {
            log.info("CheckoutSessionHelper: Checkout session created successfully");
            log.info("CheckoutSessionHelper: Response - {}", httpResponse.getBody());

            SPCheckoutSessionRes stripeCheckoutSession = jsonUtil.convertJsonToObject(
                    httpResponse.getBody(), SPCheckoutSessionRes.class);
            log.info("CheckoutSessionHelper: StripeCheckoutSession object created with providerReference: {}, hostedPageUrl: {}",
                    stripeCheckoutSession.getProviderReference(), stripeCheckoutSession.getHostedPageUrl());

            if (stripeCheckoutSession != null
                    && stripeCheckoutSession.getProviderReference() != null
                    && !stripeCheckoutSession.getProviderReference().isEmpty()
                    && stripeCheckoutSession.getHostedPageUrl() != null
                    && !stripeCheckoutSession.getHostedPageUrl().isEmpty()) {
                log.info("CheckoutSessionHelper: Valid StripeCheckoutSession object created with providerReference: {}, hostedPageUrl: {}",
                        stripeCheckoutSession.getProviderReference(), stripeCheckoutSession.getHostedPageUrl());
                return stripeCheckoutSession;
            } else {
                log.error("CheckoutSessionHelper: Invalid StripeCheckoutSession object created. Missing id or url.");
                throw new ValidationException(
                        ErrorCodeEnum.INVALID_SP_CREATE_SESSION_RESPONSE.getErrorCode(),
                        ErrorCodeEnum.INVALID_SP_CREATE_SESSION_RESPONSE.getErrorMessage(),
                        HttpStatus.BAD_GATEWAY);
            }

        }

        if (httpResponse.getStatusCode().is4xxClientError()
                || httpResponse.getStatusCode().is5xxServerError()) {

            SPErrorResponse stripeErrorResponse = jsonUtil.convertJsonToObject(
                    httpResponse.getBody(), SPErrorResponse.class);

            log.error("CheckoutSessionHelper: Failed to create checkout session. Status code: {}, Response body: {}",
                    httpResponse.getStatusCode(), httpResponse.getBody());

            throw new ValidationException(
                    stripeErrorResponse.getErrorCode(),
                    prepareErrorMessage(stripeErrorResponse),
                    (HttpStatus) httpResponse.getStatusCode());
        }

        log.error("CheckoutSessionHelper: Failed to create checkout session. Status code: {}, Response body: {}",
                httpResponse.getStatusCode(), httpResponse.getBody());
        throw new ValidationException(
                ErrorCodeEnum.INVALID_SP_CREATE_SESSION_RESPONSE.getErrorCode(),
                ErrorCodeEnum.INVALID_SP_CREATE_SESSION_RESPONSE.getErrorMessage(),
                HttpStatus.BAD_GATEWAY);

    }

    private String prepareErrorMessage(SPErrorResponse stripeErrorResponse) {
       if(stripeErrorResponse.getErrorCode().equals(Constant.STRIPE_ERROR_CODE_UNABLE_TO_PROCESS)) {
           return Constant.STRIPE_ERROR_STATIC_ERROR_RESPONSE;
       }
       return stripeErrorResponse.getErrorMessage();
    }
}
