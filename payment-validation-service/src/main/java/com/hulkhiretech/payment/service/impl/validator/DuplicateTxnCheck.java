package com.hulkhiretech.payment.service.impl.validator;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.entity.MerchantPaymentRequestEntity;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentReq;
import com.hulkhiretech.payment.repository.MerchantPaymentRequestRepository;
import com.hulkhiretech.payment.service.interfaces.BusinessValidator;
import com.hulkhiretech.payment.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DuplicateTxnCheck implements BusinessValidator {

    private final MerchantPaymentRequestRepository merchantReqRepo;
    private final JsonUtil jsonUtil;

    @Override
    public void validate(PaymentReq req) {
        log.info("validate method called req: {}", req);
        log.info("Checking for duplicate transaction with merchantReqRepo: {}",
                merchantReqRepo);

        MerchantPaymentRequestEntity entity = new MerchantPaymentRequestEntity();

        entity.setEndUserId(req.getUser().getEndUserId());
        entity.setMerchantTxnReference(req.getPayment().getMerchantTxnRef());
        entity.setTransactionRequest(jsonUtil.convertObjectToJson(req));

        try {
            MerchantPaymentRequestEntity savedEntity = merchantReqRepo.save(entity);
            log.info("Saved entity: {}", savedEntity);
        } catch (DataIntegrityViolationException ex) {
            log.error("Duplicate transaction detected for merchantTxnReference: {}. Error: {}",
                    req.getPayment().getMerchantTxnRef(), ex.getMessage(), ex);
            throw new ValidationException(
                    ErrorCodeEnum.DUPLICATE_TRANSACTION.getErrorCode(),
                    ErrorCodeEnum.DUPLICATE_TRANSACTION.getErrorMessage(),
                    HttpStatus.CONFLICT);
        }
    }
}
