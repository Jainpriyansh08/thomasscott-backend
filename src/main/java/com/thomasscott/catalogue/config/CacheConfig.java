package com.thomasscott.catalogue.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${aws.s3.presigned-url.duration-minutes:1440}")
    private int presignedGetUrlDurationMinutes;

    @Bean("presignedUrlCacheManager")
    public CacheManager presignedUrlCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("presignedUrls");
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(presignedGetUrlDurationMinutes, TimeUnit.MINUTES)
            .maximumSize(1000));
        return cacheManager;
    }
} 