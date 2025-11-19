package com.insanebiz.platform.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuration for Spring Cache with Caffeine.
 * Configures in-memory caching for permission resolution.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String PERMISSIONS_CACHE = "permissions";

    /**
     * Configure Caffeine cache manager with TTL of 5 minutes.
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(PERMISSIONS_CACHE);
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(10000)  // Maximum 10,000 cached entries
                .recordStats());     // Enable cache statistics
        return cacheManager;
    }
}
