package com.payflow.payflow_service.payment.provider;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.payflow.payflow_service.payment.enums.PaymentProvider;

class PaymentProviderRouterTest {

    @Test
    void routesToMatchingClient() {
        PaymentProviderClient razorpay = mock(PaymentProviderClient.class);
        when(razorpay.provider()).thenReturn(PaymentProvider.RAZORPAY);

        PaymentProviderRouter router = new PaymentProviderRouter(List.of(razorpay));

        assertSame(razorpay, router.clientFor(PaymentProvider.RAZORPAY));
    }

    @Test
    void nullProviderIsRejected() {
        PaymentProviderRouter router = new PaymentProviderRouter(List.of());

        assertThrows(IllegalArgumentException.class, () -> router.clientFor(null));
    }

    @Test
    void missingProviderIsRejected() {
        PaymentProviderRouter router = new PaymentProviderRouter(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> router.clientFor(PaymentProvider.RAZORPAY));
    }
}
