package com.hulkhiretech.payment.service.interfaces;

import com.hulkhiretech.payment.pojo.PaymentReq;
import com.hulkhiretech.payment.pojo.PaymentRes;


public interface PaymentService {
PaymentRes createPayment(PaymentReq paymentDetailes);

}
