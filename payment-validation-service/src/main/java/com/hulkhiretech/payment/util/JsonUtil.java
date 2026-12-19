package com.hulkhiretech.payment.util;

import java.util.LinkedHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JsonUtil {
    
    private final ObjectMapper objectMapper;
    
    public JsonUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String prepareFormattedJson(String body) {
        if (body == null || body.isBlank()) {
            throw new ValidationException(
                    ErrorCodeEnum.EMPTY_REQUEST_BODY.getErrorCode(),
                    ErrorCodeEnum.EMPTY_REQUEST_BODY.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
        }
       
        try {
            // Parse JSON while preserving order
            LinkedHashMap<String, Object> map =
                    objectMapper.readValue(body, LinkedHashMap.class);
            // Serialize back to JSON
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("Error while formatting JSON body: {}", e.getMessage(), e);
            throw new ValidationException(
                    ErrorCodeEnum.INVALID_JSON_BODY.getErrorCode(),
                    ErrorCodeEnum.INVALID_JSON_BODY.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
        }
    }

    public String convertObjectToJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            log.error("Error while converting object to JSON: {}", e.getMessage(), e);
            throw new ValidationException(
                    ErrorCodeEnum.JSON_SERIALIZATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.JSON_SERIALIZATION_FAILED.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

public <T> T convertJsonToObject(String json, Class<T> targetClass) {
    try {
        return objectMapper.readValue(json, targetClass);
    } catch (Exception e) {
        log.error("Error while converting JSON to object: {}", e.getMessage(), e);
        throw new IllegalStateException(
                "Unable to convert JSON response to " + targetClass.getSimpleName(),
                e);
    }
}

}
