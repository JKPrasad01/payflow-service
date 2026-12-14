package com.payflow.payflow_service.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.payflow.payflow_service.payment.entity.Payment;
import com.payflow.payflow_service.payment.enums.PaymentProvider;
import com.payflow.payflow_service.payment.enums.PaymentStatus;
import com.payflow.payflow_service.payment.provider.RazorpayWebhookVerifier;
import com.payflow.payflow_service.payment.repository.PaymentRepository;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class PaymentWebhookServiceTest {

    private static final String SECRET = "whsec_test";
    private static final String ORDER_ID = "order_test_1";
    private static final String PAYMENT_ID = "pay_test_1";
    private static final UUID CLIENT_APP_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private PaymentRepository paymentRepository;
    private ObjectMapper objectMapper;
    private PaymentWebhookService service;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        objectMapper = JsonMapper.builder().build();
        service = new PaymentWebhookService(
                paymentRepository,
                new RazorpayWebhookVerifier(SECRET),
                objectMapper);
    }

    @Test
    void authorizedEventMovesCreatedPaymentToPending() throws Exception {
        Payment payment = createdPayment();
        when(paymentRepository.findByProviderOrderId(ORDER_ID))
                .thenReturn(Optional.of(payment));

        String body = event("payment.authorized", PAYMENT_ID, ORDER_ID);
        service.processWebhook(body, sign(body));

        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(PAYMENT_ID, payment.getProviderPaymentId());
    }

    @Test
    void capturedEventMovesPendingPaymentToSucceeded() throws Exception {
        Payment payment = createdPayment();
        payment.markPending(PAYMENT_ID);
        when(paymentRepository.findByProviderOrderId(ORDER_ID))
                .thenReturn(Optional.of(payment));

        String body = event("payment.captured", PAYMENT_ID, ORDER_ID);
        service.processWebhook(body, sign(body));

        assertEquals(PaymentStatus.SUCCEEDED, payment.getStatus());
    }

    @Test
    void failedEventMovesPendingPaymentToFailed() throws Exception {
        Payment payment = createdPayment();
        payment.markPending(PAYMENT_ID);
        when(paymentRepository.findByProviderOrderId(ORDER_ID))
                .thenReturn(Optional.of(payment));

        String body = event("payment.failed", PAYMENT_ID, ORDER_ID);
        service.processWebhook(body, sign(body));

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
    }

    @Test
    void invalidSignatureIsRejected() {
        String body = event("payment.authorized", PAYMENT_ID, ORDER_ID);

        assertThrows(IllegalArgumentException.class,
                () -> service.processWebhook(body, "deadbeef"));
    }

    @Test
    void missingOrderIdIsRejected() throws Exception {
        String body = """
                {"event":"payment.authorized","payload":{"payment":{"entity":{"id":"%s","status":"authorized"}}}}
                """.formatted(PAYMENT_ID);

        assertThrows(IllegalArgumentException.class,
                () -> service.processWebhook(body, sign(body)));
    }

    private Payment createdPayment() {
        return new Payment(CLIENT_APP_ID, new BigDecimal("10.00"), "INR",
                PaymentProvider.RAZORPAY, "order-key");
    }

    private static String event(String event, String paymentId, String orderId) {
        return """
                {
                  "event": "%s",
                  "payload": {
                    "payment": {
                      "entity": {
                        "id": "%s",
                        "order_id": "%s",
                        "status": "authorized"
                      }
                    }
                  }
                }
                """.formatted(event, paymentId, orderId);
    }

    private static String sign(String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
    }
}
