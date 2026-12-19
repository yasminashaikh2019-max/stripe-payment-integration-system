package com.hulkhiretech.payment.service.impl;

import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ValidatorRuleEnum;
import com.hulkhiretech.payment.dto.HttpRequest;
import com.hulkhiretech.payment.pojo.PaymentReq;
import com.hulkhiretech.payment.pojo.PaymentRes;
import com.hulkhiretech.payment.repository.ValidationRuleRepository;
import com.hulkhiretech.payment.service.cache.interfaces.ValidatorCache;
import com.hulkhiretech.payment.service.client.StripeProviderClient;
import com.hulkhiretech.payment.service.helper.StripeProviderHelper;
import com.hulkhiretech.payment.service.interfaces.BusinessValidator;
import com.hulkhiretech.payment.service.interfaces.PaymentService;
import com.hulkhiretech.payment.stripeprovider.SPCheckoutSessionRes;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final ApplicationContext applicationContext;
    private final ValidationRuleRepository validationRuleRepository;
    private final ValidatorCache validatorCache;
    private final StripeProviderHelper stripeProviderHelper;
    private final StripeProviderClient stripeProviderClient;

    public PaymentServiceImpl(ApplicationContext applicationContext,
            ValidationRuleRepository validationRuleRepository,
            ValidatorCache validatorCache,
            StripeProviderHelper stripeProviderHelper,
            StripeProviderClient stripeProviderClient) {
        this.applicationContext = applicationContext;
        this.validationRuleRepository = validationRuleRepository;
        this.validatorCache = validatorCache;
        this.stripeProviderHelper = stripeProviderHelper;
        this.stripeProviderClient = stripeProviderClient;
    }

    @Override
    public PaymentRes createPayment(PaymentReq paymentDetails) {
        log.info("Creating payment with details: {}", paymentDetails);

        log.info("Validator rule list from properties rules: {}", validatorCache.getValidatorRules());

        validatorCache.getValidatorRules().forEach(rule -> {
            log.info("Validator rule: {}", rule);
            Class<? extends BusinessValidator> validatorClass = ValidatorRuleEnum
                    .getValidatorClassByName(rule);

            BusinessValidator bean = applicationContext.getBean(validatorClass);
            log.info("Running validator: {} - Bean reference: {}", validatorClass.getSimpleName(), bean);

            bean.validate(paymentDetails);
        });

        log.info("All validators passed successfully. Proceeding with payment processing.");

        // Invoke Stripe Provider Microservice
        log.info("Invoking Stripe provider microservice for payment processing");
        HttpRequest httpRequest = stripeProviderHelper.prepareHttpRequest(paymentDetails);
        
        // Pass the prepared request to Stripe provider client and get response
        ResponseEntity<String> stripeResponse = stripeProviderClient.makeHttpCall(httpRequest);
        log.info("Stripe payment response: {}", stripeResponse.getBody());

        SPCheckoutSessionRes response = stripeProviderHelper.processHttpResponse(stripeResponse);
        
        log.info("Processed Stripe response: {}", response);
        
        // Populate PaymentRes from SPCheckoutSessionRes
        PaymentRes paymentRes = new PaymentRes();
        paymentRes.setId(response.getProviderReference());
        paymentRes.setHostedPageUrl(response.getHostedPageUrl());
        
        log.info("PaymentRes populated with id: {}, hostedPageUrl: {}", 
                paymentRes.getId(), paymentRes.getHostedPageUrl());

        return paymentRes;
    }
}
