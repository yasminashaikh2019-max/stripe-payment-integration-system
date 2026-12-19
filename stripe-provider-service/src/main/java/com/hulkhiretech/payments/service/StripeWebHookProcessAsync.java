package com.hulkhiretech.payments.service;

import com.hulkhiretech.payments.controller.CheckoutSessionController;
import com.hulkhiretech.payments.constant.StripeWebhookConstants;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.stripe.StripeCheckoutSession;
import com.hulkhiretech.payments.util.JsonUtil;
import com.stripe.model.Event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@Slf4j 
@RequiredArgsConstructor
public class StripeWebHookProcessAsync {
    private final CheckoutSessionController checkoutSessionController;
    private final JsonUtil jsonUtil;

    @Async
    public void processEventAsync(Event event){
        log.info("StripeWebHookProcessAsync: Processing webhook event asyncronously");
        String dataObject = event.getDataObjectDeserializer().getRawJson();
        log.info("StripeWebHookprocessAsync: Evnet Data Object: {}", dataObject);
        StripeCheckoutSession stripeCheckoutSession = jsonUtil.convertJsonToObject(
                dataObject, StripeCheckoutSession.class);


        log.info("StripeWebHookProcessAsync: Deserialized checkout session id: {}",
                stripeCheckoutSession.getId());


                if(stripeCheckoutSession != null
                    && stripeCheckoutSession.getId() != null
                    && StripeWebhookConstants.PAYMENT_STATUS_PAID.equalsIgnoreCase(
                            stripeCheckoutSession.getPaymentStatus())){
                        log.info("StripeWebHookProcessAsync: successfully deserilaized event data to stripe:{}");
                   log.info("Further call processing service with final success ID:{}",stripeCheckoutSession.getId());
                    }else{
                        log.error("StripeWebHookProcessAsync:Failed to deserilaized event data to StripeCheckoutSession");

                    }
                
    }

}
