package com.payflow.payflow_service.payment.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.payflow.payflow_service.common.exception.GlobalExceptionHandler;
import com.payflow.payflow_service.payment.service.PaymentWebhookService;

@WebMvcTest(RazorpayWebhookController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class RazorpayWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentWebhookService paymentWebhookService;

    @Test
    void validSignatureHeaderDelegatesToService() throws Exception {
        String body = "{\"event\":\"payment.authorized\"}";

        mockMvc.perform(post("/webhooks/razorpay")
                .header("X-Razorpay-Signature", "signature")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk());

        verify(paymentWebhookService).processWebhook(eq(body), eq("signature"));
    }

    @Test
    void missingSignatureHeaderReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/webhooks/razorpay")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"event\":\"payment.authorized\"}"))
                .andExpect(status().isBadRequest());
    }
}
