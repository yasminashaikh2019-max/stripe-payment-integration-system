package com.hulkhiretech.payments.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.dto.HttpRequest;
import com.hulkhiretech.payments.exception.StripeProviderException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class HttpServiceEngine {

    private final RestClient restClient;

    public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {
        log.info("HttpServiceEngine: Processing HTTP call (dummy implementation)");

        try {
            ResponseEntity<String> httpResponse = restClient.method(httpRequest.getMethod())
                    .uri(httpRequest.getUrl())
                    .headers(restClientHeaders -> restClientHeaders.addAll(httpRequest.getHeaders()))
                    .body(httpRequest.getReqBody())
                    .retrieve()
                    .toEntity(String.class);

            log.info("HttpServiceEngine: HTTP call completed with httpResponse: {}", httpResponse);

            return httpResponse;
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("HttpServiceEngine: HTTP Client Error occurred", e);
            // log error response body
            log.error("HttpServiceEngine: Error response body: {}", e.getResponseBodyAsString());

            // Handle 503 Service Unavailable and 504 Gateway Timeout separately
            HttpStatus statusCode = (HttpStatus) e.getStatusCode();
            if (statusCode == HttpStatus.SERVICE_UNAVAILABLE || statusCode == HttpStatus.GATEWAY_TIMEOUT) {
                log.error("HttpServiceEngine: Service Unavailable (503) or Gateway Timeout (504) error occurred");
                throw new StripeProviderException(
                        ErrorCodeEnum.HTTP_SERVICE_ERROR.getErrorCode(),
                        ErrorCodeEnum.HTTP_SERVICE_ERROR.getErrorMessage(),
                        statusCode);
            }

            return new ResponseEntity<>(e.getResponseBodyAsString(), e.getResponseHeaders(), e.getStatusCode());
        } catch (Exception e) {
            log.error("HttpServiceEngine: Exception occurred during HTTP call", e);
            throw new StripeProviderException(
                    ErrorCodeEnum.HTTP_SERVICE_ERROR.getErrorCode(),
                    ErrorCodeEnum.HTTP_SERVICE_ERROR.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}