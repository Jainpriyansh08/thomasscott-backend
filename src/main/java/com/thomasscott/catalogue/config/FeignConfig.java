package com.thomasscott.catalogue.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "com.thomasscott.catalogue.client")
public class FeignConfig {
} 