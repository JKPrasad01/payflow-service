package com.payflow.payflow_service.clientapp.dto;

import com.payflow.payflow_service.payment.enums.PaymentProvider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterClientAppRequest(

        @NotBlank(message = "Client app name must not be blank")
        @Size(max = 100, message = "Client app name must be at most 100 characters")
        String name,

        @Size(max = 500, message = "Callback URL must be at most 500 characters")
        String callbackUrl,

        PaymentProvider provider) {
}
