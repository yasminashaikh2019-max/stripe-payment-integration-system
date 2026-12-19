package com.hulkhiretech.payment.constant;

import org.springframework.http.HttpStatus;

import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.service.interfaces.BusinessValidator;
import com.hulkhiretech.payment.service.impl.validator.DuplicateTxnCheck;
import com.hulkhiretech.payment.service.impl.validator.PaymentAttemptThresholdCheck;

public enum ValidatorRuleEnum {
    DUPLICATION_TXN_RULE("DUPLICATION_TXN_RULE", DuplicateTxnCheck.class),
    PAYMENT_ATTEMPT_THRESHOLD_RULE("PAYMENT_ATTEMPT_THRESHOLD_RULE", PaymentAttemptThresholdCheck.class);

    private final String validatorName;
    private final Class<? extends BusinessValidator> validatorClass;

    ValidatorRuleEnum(String validatorName, Class<? extends BusinessValidator> validatorClass) {
        this.validatorName = validatorName;
        this.validatorClass = validatorClass;
    }

    public String getValidatorName() {
        return validatorName;
    }

    public Class<? extends BusinessValidator> getValidatorClass() {
        return validatorClass;
    }

    public static Class<? extends BusinessValidator> getValidatorClassByName(String validatorName) {
        for (ValidatorRuleEnum rule : ValidatorRuleEnum.values()) {
            if (rule.validatorName.equals(validatorName)) {
                return rule.validatorClass;
            }
        }
        throw new ValidationException(
            ErrorCodeEnum.VALIDATOR_NOT_FOUND.getErrorCode(),
            ErrorCodeEnum.VALIDATOR_NOT_FOUND.getErrorMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
