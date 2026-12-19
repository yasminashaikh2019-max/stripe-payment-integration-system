package com.hulkhiretech.payments.pojo;

public class ErrorResponse {

    private final Object errorCode;
    private final Object errorMessage;

    public ErrorResponse(Object errorCode2, Object errorMessage2) {
        this.errorCode = errorCode2;
        this.errorMessage = errorMessage2;
    }

    public Object getErrorCode() {
        return errorCode;
    }

    public Object getErrorMessage() {
        return errorMessage;
    }
}
