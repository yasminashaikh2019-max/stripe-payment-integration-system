
package com.hulkhiretech.payments.exception;

import org.springframework.http.HttpStatus;

import com.hulkhiretech.payments.pojo.ErrorResponse;

public class StripeProviderException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final ErrorResponse errorResponse;
    

    public StripeProviderException(
            HttpStatus httpStatus,
            ErrorResponse errorResponse) {

        super(String.valueOf(errorResponse.getErrorMessage()));

        this.httpStatus = httpStatus;
        this.errorResponse = errorResponse;
    }

    public StripeProviderException(
            String errorCode,
            String errorMessage,
            HttpStatus httpStatus) {

        super(errorMessage);

        this.httpStatus = httpStatus;

        this.errorResponse = new ErrorResponse(
                errorCode,
                errorMessage
        );
    }

    public StripeProviderException(
            String errorCode,
            String errorMessage,
            HttpStatus httpStatus,
            Throwable cause) {

        super(errorMessage, cause);

        this.httpStatus = httpStatus;
        this.errorResponse = new ErrorResponse(errorCode, errorMessage);
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public ErrorResponse getErrorResponse() {
        return errorResponse;
    }

    public Object getErrorCode() {
        return errorResponse.getErrorCode();
    }

    public Object getErrorMessage() {
        return errorResponse.getErrorMessage();
    }
}
