package com.hulkhiretech.payments.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;
import com.hulkhiretech.payments.service.impl.CheckOutSessionServiceIMPL;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/checkout/sessions")
public class CheckoutSessionController {

    private final CheckOutSessionServiceIMPL checkoutSessionService;

    @PostMapping
    public ResponseEntity<CheckoutSessionRes> createSession(
        @RequestBody CheckoutSessionRequest request) {
        log.info("CheckoutSessionController: Processing create session request");
        log.info("CheckoutSessionController: Request: {}", request);
        
        CheckoutSessionRes response = checkoutSessionService.createSession(request);
        
        log.info("CheckoutSessionController: Response received: {}", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
