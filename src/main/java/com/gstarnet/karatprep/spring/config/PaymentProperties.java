package com.gstarnet.karatprep.spring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "payments")
public record PaymentProperties(List<String> supportedCurrencies, int maxBatchSize) {
}
