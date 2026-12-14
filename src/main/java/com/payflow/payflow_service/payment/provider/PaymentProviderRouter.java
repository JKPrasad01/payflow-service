package com.payflow.payflow_service.payment.provider;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.payflow.payflow_service.payment.enums.PaymentProvider;

/**
 * Selects the {@link PaymentProviderClient} strategy for a tenant's configured
 * provider. Adding a new provider means adding one more bean, not editing this
 * router.
 */
@Component
public class PaymentProviderRouter {

    private final Map<PaymentProvider, PaymentProviderClient> clients;

    public PaymentProviderRouter(List<PaymentProviderClient> providers) {
        this.clients = providers.stream()
                .collect(Collectors.toUnmodifiableMap(
                        PaymentProviderClient::provider,
                        Function.identity()));
    }

    public PaymentProviderClient clientFor(PaymentProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("Payment provider must not be null");
        }

        PaymentProviderClient client = clients.get(provider);
        if (client == null) {
            throw new IllegalArgumentException(
                    "No payment provider is configured for " + provider);
        }

        return client;
    }
}
