package com.payflow.payflow_service.auth;

import java.util.UUID;

import com.payflow.payflow_service.payment.enums.PaymentProvider;

/**
 * The authenticated caller. clientAppId drives tenant isolation and provider
 * drives payment routing.
 */
public record ClientPrincipal(
        UUID clientAppId,
        String name,
        PaymentProvider provider) {
}