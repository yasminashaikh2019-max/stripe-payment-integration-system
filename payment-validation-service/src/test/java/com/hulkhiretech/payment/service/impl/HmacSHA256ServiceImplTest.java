package com.hulkhiretech.payment.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;

class HmacSHA256ServiceImplTest {

    @Test
    void throwsValidationExceptionForMismatchedSignature() {
        HmacSHA256ServiceImpl service = new HmacSHA256ServiceImpl();
        ReflectionTestUtils.setField(service, "secretKey", "test-secret");

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> service.verifySignature("{}", "invalid-signature"));

        assertEquals(ErrorCodeEnum.HMAC_SIGNATURE_MISMATCH.getErrorCode(), exception.getErrorCode());
        assertEquals(ErrorCodeEnum.HMAC_SIGNATURE_MISMATCH.getErrorMessage(), exception.getErrorMessage());
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getHttpStatus());
    }
}
