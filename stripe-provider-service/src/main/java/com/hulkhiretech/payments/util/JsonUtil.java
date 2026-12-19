package com.hulkhiretech.payments.util;
import java.util.LinkedHashMap;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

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
            throw new RuntimeException("Request body is empty");
        }

        try {
            LinkedHashMap<String, Object> map =
                    objectMapper.readValue(body, LinkedHashMap.class);

            return objectMapper.writeValueAsString(map);

        } catch (Exception e) {

            log.error("Error while formatting JSON body: {}", e.getMessage(), e);

            throw new RuntimeException("Invalid JSON body", e);
        }
    }

    public <T> T convertJsonToObject(String json, Class<T> targetType) {

        if (json == null || json.isBlank()) {
            throw new RuntimeException("JSON input is empty");
        }

        try {
            return objectMapper.readValue(json, targetType);

        } catch (Exception e) {

            log.error("Error while converting JSON to object: {}", e.getMessage(), e);

            throw new RuntimeException("Invalid JSON input", e);
        }
    }

    public String convertedObjectJson(Object object) {

        try {
            return objectMapper.writeValueAsString(object);

        } catch (Exception e) {

            log.error("Error while converting object to JSON: {}", e.getMessage(), e);

            throw new RuntimeException("Failed to serialize error response to JSON", e);
        }
    }
}
