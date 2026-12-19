package com.hulkhiretech.payment.service.interfaces;

public interface HmacSHA256Service {
    String generateSignature(String jsonInput);

    //verify signature method
    void verifySignature(String jsonInput, String incomingHmacSignature);
}
