package com.onlinebank.common.config;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public MeterBinder applicationMetricsBinder(
            @Value("${spring.application.name:unknown}") String applicationName) {
        return registry -> {
            registry.config().commonTags("system", "online-bank");
            Gauge.builder("bank.application.info", () -> 1)
                    .description("Application information")
                    .tag("application", applicationName)
                    .register(registry);
        };
    }
}
