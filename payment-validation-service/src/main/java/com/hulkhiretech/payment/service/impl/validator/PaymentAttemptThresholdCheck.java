package com.hulkhiretech.payment.service.impl.validator;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentReq;
import com.hulkhiretech.payment.repository.MerchantPaymentRequestRepository;
import com.hulkhiretech.payment.service.cache.interfaces.ValidatorCache;
import com.hulkhiretech.payment.service.interfaces.BusinessValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentAttemptThresholdCheck implements BusinessValidator {

    private final MerchantPaymentRequestRepository merchantPaymentRequestRepository;
    private final ValidatorCache validatorCache;

    @Override
    public void validate(PaymentReq req) {

        Map<String, String> params = validatorCache.getValidatorParams("PAYMENT_ATTEMPT_THRESHOLD_RULE");
        int threshold = Integer.parseInt(params.get("max_payment_threshold"));
        int durationInMinutes = Integer.parseInt(params.get("duration_in_mins"));

        long count = merchantPaymentRequestRepository.countByEndUserIdAndCreatedAtAfter(
                req.getUser().getEndUserId(),
                LocalDateTime.now().minusMinutes(durationInMinutes));

        log.info("Count of payment attempts for endUserId {} in the last {} minutes: {}",
                req.getUser().getEndUserId(), durationInMinutes, count);

        if (count > threshold) {
            log.error("Payment attempt threshold exceeded for endUserId {}. Count: {}, Threshold: {}",
                    req.getUser().getEndUserId(), count, threshold);
            throw new ValidationException(
                    ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED.getErrorCode(),
                    ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED.getErrorMessage(),
                    HttpStatus.TOO_MANY_REQUESTS);
        }

        log.info("Validate method called req: {}", req);
    }
}
