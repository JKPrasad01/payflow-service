package com.payflow.payflow_service.payment.provider;

import java.math.BigDecimal;

import com.payflow.payflow_service.payment.enums.PaymentProvider;

public  interface  PaymentProviderClient {

    PaymentProvider provider();

    String createPayment(
        BigDecimal amount,
        String currency,
        String internalPaymentId
    );
}
