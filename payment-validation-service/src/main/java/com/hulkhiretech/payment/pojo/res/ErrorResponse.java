package com.hulkhiretech.payment.pojo.res;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Error response object returned when an exception occurs.
 */
@Data
@AllArgsConstructor
public class ErrorResponse {

    private String errorCode;
    private String errorMessage;
}
