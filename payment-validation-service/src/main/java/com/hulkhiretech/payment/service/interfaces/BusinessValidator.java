package com.hulkhiretech.payment.service.interfaces;

import com.hulkhiretech.payment.pojo.PaymentReq;

public interface BusinessValidator {
    void validate(PaymentReq req);
}
