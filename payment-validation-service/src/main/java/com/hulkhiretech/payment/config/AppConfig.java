package com.hulkhiretech.payment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Application Configuration
 * 
 * This class provides application-level bean configurations
 * including REST client setup and other service configurations.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AppConfig {

     @Bean
    public RestClient restClient(
        RestClient.Builder builder) {
            
        return builder.build();
    }

}
