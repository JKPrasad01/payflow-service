package com.payflow.payflow_service.clientapp.dto;

import java.util.UUID;

import com.payflow.payflow_service.payment.enums.PaymentProvider;

/**
 * The apiKey and webhookSecret are returned only once, at registration time.
 */
public record RegisteredClientAppResponse(
        UUID id,
        String name,
        String keyPrefix,
        String apiKey,
        String webhookSecret,
        PaymentProvider provider) {
}
