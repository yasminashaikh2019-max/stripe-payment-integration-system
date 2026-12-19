package com.hulkhiretech.payment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payment.pojo.PaymentReq;
import com.hulkhiretech.payment.pojo.PaymentRes;
import com.hulkhiretech.payment.service.interfaces.PaymentService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;


@RestController
@RequestMapping("/v1/payments")
@Slf4j 
public class PaymentController {

    private final PaymentService paymentServiceRef;

    public PaymentController(PaymentService paymentService) {
        this.paymentServiceRef = paymentService;
    }

    // default 200
    @PostMapping
    public PaymentRes createPayment(@Valid @RequestBody PaymentReq paymentDetails) {

        

        log.info("Received payment request with details: {}", paymentDetails);

        PaymentRes response = paymentServiceRef.createPayment(paymentDetails);

        log.info("Payment response: {}", response);
        return response;
    }

    @GetMapping("/{id}")
    public String getPayment(@PathVariable("id") String paymentId) {
        log.info("Received request to get payment with ID: {}", paymentId);

        // Implement the logic to retrieve the payment details by ID
        String response = "Payment details for ID: " + paymentId;

        log.info("Payment response: {}", response);
        return response;
    }

}
