package com.hulkhiretech.payment.service.cache;

import com.hulkhiretech.payment.entity.ValidationRuleEntity;
import com.hulkhiretech.payment.repository.ValidationRuleRepository;
import com.hulkhiretech.payment.service.cache.interfaces.ValidatorCache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "validator.type", havingValue = "local", matchIfMissing = true)
public class ValidatorCacheLocal implements ValidatorCache {

    private final ValidationRuleRepository validationRuleRepository;

    private List<String> validatorRules;

    private Map<String, Map<String, String>> validatorParams;

    @PostConstruct
    void init() {
        log.info("Initializing ValidatorCache");
        List<ValidationRuleEntity> validationRules = validationRuleRepository.findActiveRulesWithParams();
        
        validatorRules = validationRules.stream()
                .map(ValidationRuleEntity::getValidatorName)
                .toList();

        validatorParams = new HashMap<>();
        validationRules.forEach(rule -> {
            Map<String, String> paramMap = rule.getParams().stream()
                    .collect(Collectors.toMap(
                            param -> param.getParamName(),
                            param -> param.getParamValue()
                    ));
            validatorParams.put(rule.getValidatorName(), paramMap);
        });

        log.info("Validator rules loaded: {}", validatorRules); 
        log.info("Validator parameters loaded: {}", validatorParams);
        log.info("Validator data loaded");
    }

    public List<String> getValidatorRules() {
        return validatorRules;
    }

    public Map<String, String> getValidatorParams(String validatorName) {
        return validatorParams.get(validatorName);
    }

}
