package com.hulkhiretech.payments.service.interfaces;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;

@Service
public interface CheckOutSessionServices {
    CheckoutSessionRes createSession(CheckoutSessionRequest request);

}
