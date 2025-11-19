package com.insanebiz.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Configuration for enabling asynchronous method execution.
 * Used for non-blocking audit logging.
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
