package com.payflow.payflow_service.payment.provider;


import com.payflow.payflow_service.payment.enums.PaymentProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class StripePaymentProviderClient implements PaymentProviderClient{


    @Override
    public PaymentProvider provider() {
        return PaymentProvider.STRIPE;
    }

    @Override
    public String createPayment(
            BigDecimal amount,
            String currency,
            String internalPaymentId
    ) {
        return "";
    }
}
