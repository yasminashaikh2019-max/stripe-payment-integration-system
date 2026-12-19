package com.hulkhiretech.payments.service.helper;

import java.util.AbstractMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.constant.StripeRequestConstants;
import com.hulkhiretech.payments.dto.HttpRequest;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.stripe.StripeCheckoutSession;
import com.hulkhiretech.payments.stripe.StripeErrorResponse;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckOutSessionHelper {

        @Value("${stripe.api.url}")
        private String url;

        private final JsonUtil jsonUtil;

        public HttpRequest prepareHttpRequest(CheckoutSessionRequest request) {
                log.info("CheckoutSessionHelper: Preparing HTTP request for checkout session request: {}",
                                request);

                HttpHeaders usecaseHeaders = new HttpHeaders();
                usecaseHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                log.info("CheckoutSessionHelper: HTTP headers configured with basic auth and content type");

                MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

                formData.add(StripeRequestConstants.MODE, StripeRequestConstants.MODE_PAYMENT);
                formData.add(StripeRequestConstants.CANCEL_URL, request.getCancelUrl());
                formData.add(StripeRequestConstants.SUCCESS_URL, request.getSuccessUrl());
                log.info("CheckoutSessionHelper: Form data base fields added (mode, cancel_url, success_url)");

                for (int i = 0; i < request.getLineItems().size(); i++) {
                        CheckoutSessionRequest.LineItem lineItem = request.getLineItems().get(i);
                        String prefix = StripeRequestConstants.LINE_ITEMS_PREFIX + "[" + i + "]";

                        formData.add(prefix + StripeRequestConstants.QUANTITY, String.valueOf(lineItem.getQuantity()));

                        formData.add(prefix + StripeRequestConstants.PRICE_DATA_CURRENCY, lineItem.getCurrency());
                        formData.add(prefix + StripeRequestConstants.PRODUCT_DATA_NAME, lineItem.getProductName());
                        formData.add(prefix + StripeRequestConstants.PRICE_DATA_UNIT_AMOUNT,
                                        String.valueOf(lineItem.getUnitAmount()));
                        log.info("CheckoutSessionHelper: Line item {} added to form data", i);
                }

                // Create HttpRequest object
                HttpRequest httpRequest = new HttpRequest();
                httpRequest.setMethod(HttpMethod.POST);
                httpRequest.setUrl(url);
                httpRequest.setHeaders(usecaseHeaders);
                httpRequest.setReqBody(formData);

                log.info("CheckoutSessionHelper: HTTP request object created and configured httpRequest: {}",
                                httpRequest);
                return httpRequest;
        }

        public StripeCheckoutSession processHttpResponse(ResponseEntity<String> httpResponse) {
                log.info("CheckoutSessionHelper: Preparing HTTP response for checkout session creation httpResponse: {}",
                                httpResponse);

                // if its 2xx success
                if (httpResponse.getStatusCode().is2xxSuccessful()) {
                        log.info("CheckoutSessionHelper: Checkout session created successfully");
                        log.info("CheckoutSessionHelper: Response - {}", httpResponse.getBody());

                        StripeCheckoutSession stripeCheckoutSession = jsonUtil.convertJsonToObject(
                                        httpResponse.getBody(), StripeCheckoutSession.class);
                        log.info("CheckoutSessionHelper: StripeCheckoutSession object created with id: {}, url: {}",
                                        stripeCheckoutSession.getId(), stripeCheckoutSession.getUrl());

                        if (stripeCheckoutSession != null
                                        && stripeCheckoutSession.getId() != null
                                        && !stripeCheckoutSession.getId().isEmpty()
                                        && stripeCheckoutSession.getUrl() != null
                                        && !stripeCheckoutSession.getUrl().isEmpty()) {
                                log.info("CheckoutSessionHelper: Valid StripeCheckoutSession object created with id: {}, url: {}",
                                                stripeCheckoutSession.getId(), stripeCheckoutSession.getUrl());
                                return stripeCheckoutSession;
                        } else {
                                log.error("CheckoutSessionHelper: Invalid StripeCheckoutSession object created. Missing id or url.");
                                throw new StripeProviderException(
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorCode(),
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorMessage(),
                                                HttpStatus.BAD_GATEWAY);
                        }

                }

                // if 4xx or 5xx error
                if (httpResponse.getStatusCode().is4xxClientError()
                                || httpResponse.getStatusCode().is5xxServerError()) {

                        StripeErrorResponse stripeErrorResponse = jsonUtil.convertJsonToObject(
                                        httpResponse.getBody(), StripeErrorResponse.class);

                        log.error("CheckoutSessionHelper: Failed to create checkout session. Status code: {}, Response body: {}",
                                        httpResponse.getStatusCode(), httpResponse.getBody());
                        throw new StripeProviderException(
                                        ErrorCodeEnum.STRIPE_ERROR.getErrorCode(),
                                        prepareErrorMessage(stripeErrorResponse),
                                        (HttpStatus) httpResponse.getStatusCode());
                }

                log.error("CheckoutSessionHelper: Failed to create checkout session. Status code: {}, Response body: {}",
                                httpResponse.getStatusCode(), httpResponse.getBody());
                throw new StripeProviderException(
                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorCode(),
                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorMessage(),
                                HttpStatus.BAD_GATEWAY);

        }

        public String prepareErrorMessage(StripeErrorResponse response) {
                if (response == null || response.getError() == null) {
                        return "";
                }

                var error = response.getError();

                return Stream.of(
                                new AbstractMap.SimpleEntry<>("type", error.getType()),
                                new AbstractMap.SimpleEntry<>("message", error.getMessage()),
                                new AbstractMap.SimpleEntry<>("param", error.getParam()),
                                new AbstractMap.SimpleEntry<>("code", error.getCode()))
                                .filter(entry -> entry.getValue() != null)
                                .map(entry -> entry.getKey() + ":" + entry.getValue())
                                .collect(Collectors.joining("|"));
        }

}
