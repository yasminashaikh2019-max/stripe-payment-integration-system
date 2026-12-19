package com.hulkhiretech.payment.constant;

import lombok.Getter;

@Getter 
public enum ErrorCodeEnum {
    GENERIC_ERROR("10000", "Something went wrong. Please try again later."),
    INVALID_FIRST_NAME("10001", "Invalid First name. Contains 'TEMP'"),
    VALIDATOR_NOT_FOUND("10002", "No validator found for the configured validator name."),
    EMPTY_REQUEST_BODY("10003", "Request body cannot be null or empty."),
    INVALID_JSON_BODY("10004", "Request body must be a valid JSON object."),
    JSON_SERIALIZATION_FAILED("10005", "Failed to convert error response to JSON."),
    HMAC_GENERATION_FAILED("10006", "Failed to generate HMAC-SHA256 signature."),
    MISSING_HMAC_SIGNATURE("10007", "Incoming HMAC signature cannot be null or empty."),
    HMAC_SIGNATURE_MISMATCH("10008", "HMAC signature mismatch. Payment request is invalid."),
    HMAC_VERIFICATION_FAILED("10009", "Failed to verify HMAC-SHA256 signature."),
    DUPLICATE_TRANSACTION("10010", "Duplicate transaction. This payment request has already been submitted."),
    PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED("10011", "Payment attempt threshold exceeded. Please try again later."),
    HTTP_SERVICE_ERROR("10014", "HTTP service error occurred during the request."),
    INVALID_SP_CREATE_SESSION_RESPONSE("10015", "Invalid Stripe provider create session response. Missing provider reference or hosted page URL."),
    INVALID_REQUEST_FIELDS("10016", "Request contains invalid fields.");

    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}