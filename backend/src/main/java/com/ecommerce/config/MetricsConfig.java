package com.ecommerce.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;

/**
 * Metrics Configuration
 * Ensures custom metrics are registered and available for Prometheus
 */
@Configuration
public class MetricsConfig {

    /**
     * Customize meter registry with common tags
     */
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config().commonTags(
            "application", "product-service",
            "environment", System.getProperty("ENVIRONMENT", "development")
        );
    }

    /**
     * Register custom metrics
     * These will be available in Prometheus even if no requests have been made
     */
    @Bean
    public Counter productCreatedCounter(MeterRegistry meterRegistry) {
        return Counter.builder("products.created")
            .description("Total number of products created")
            .tag("service", "product-service")
            .register(meterRegistry);
    }

    @Bean
    public Counter productViewedCounter(MeterRegistry meterRegistry) {
        return Counter.builder("products.viewed")
            .description("Total number of product views")
            .tag("service", "product-service")
            .register(meterRegistry);
    }

    @Bean
    public Counter categoryCreatedCounter(MeterRegistry meterRegistry) {
        return Counter.builder("categories.created")
            .description("Total number of categories created")
            .tag("service", "product-service")
            .register(meterRegistry);
    }
}