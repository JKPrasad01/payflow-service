package com.payflow.payflow_service.payment.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.payflow.payflow_service.payment.service.PaymentWebhookService;

@RestController
@RequestMapping("/webhooks")
public class RazorpayWebhookController {

    private final PaymentWebhookService paymentWebhookService;

    public RazorpayWebhookController(PaymentWebhookService paymentWebhookService) {
        this.paymentWebhookService = paymentWebhookService;
    }

    @PostMapping(value = "/razorpay", consumes = MediaType.APPLICATION_JSON_VALUE)
    public void handle(
            @RequestBody String rawBody,
            @RequestHeader("X-Razorpay-Signature") String signature) {

        paymentWebhookService.processWebhook(rawBody, signature);
    }
}
