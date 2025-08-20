package com.thomasscott.catalogue.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WeshopFeignConfig {
    @Value("${weshop.api.key}")
    private String apiKey;

    @Bean
    public RequestInterceptor weshopAuthInterceptor() {
        return template -> template.header("Authorization", apiKey);
    }
} 