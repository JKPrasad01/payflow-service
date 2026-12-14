package com.payflow.payflow_service.clientapp.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.payflow.payflow_service.clientapp.service.ClientAppService;
import com.payflow.payflow_service.common.exception.GlobalExceptionHandler;
import com.payflow.payflow_service.payment.enums.PaymentProvider;

@WebMvcTest(AdminClientAppController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AdminClientAppControllerTest {

    private static final UUID CLIENT_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientAppService clientAppService;

    @Test
    void registerReturnsRawKeyOnce() throws Exception {
        when(clientAppService.register(eq("Shop"), isNull(), isNull()))
                .thenReturn(new ClientAppService.RegisteredClient(
                        CLIENT_ID,
                        "Shop",
                        "pfk_ab12cd34",
                        "pfk_ab12cd34.raw-secret",
                        "whsec_xyz",
                        PaymentProvider.RAZORPAY));

        mockMvc.perform(post("/admin/client-apps")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Shop\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(CLIENT_ID.toString()))
                .andExpect(jsonPath("$.data.apiKey").value("pfk_ab12cd34.raw-secret"))
                .andExpect(jsonPath("$.data.webhookSecret").value("whsec_xyz"))
                .andExpect(jsonPath("$.data.provider").value("RAZORPAY"));
    }

    @Test
    void registerWithBlankNameReturnsValidationError() throws Exception {
        mockMvc.perform(post("/admin/client-apps")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void revokeReturnsNoContent() throws Exception {
        mockMvc.perform(post("/admin/client-apps/{id}/revoke", CLIENT_ID))
                .andExpect(status().isNoContent());
    }
}
