package com.payflow.payflow_service.clientapp.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.payflow.payflow_service.clientapp.dto.RegisterClientAppRequest;
import com.payflow.payflow_service.clientapp.dto.RegisteredClientAppResponse;
import com.payflow.payflow_service.clientapp.service.ClientAppService;
import com.payflow.payflow_service.common.api.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin/client-apps")
public class AdminClientAppController {

    private final ClientAppService clientAppService;

    public AdminClientAppController(ClientAppService clientAppService) {
        this.clientAppService = clientAppService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegisteredClientAppResponse> register(
            @Valid @RequestBody RegisterClientAppRequest request) {

        ClientAppService.RegisteredClient registered = clientAppService.register(
                request.name(),
                request.callbackUrl(),
                request.provider());

        RegisteredClientAppResponse response = new RegisteredClientAppResponse(
                registered.id(),
                registered.name(),
                registered.keyPrefix(),
                registered.apiKey(),
                registered.webhookSecret(),
                registered.provider());

        return ApiResponse.success(response);
    }

    @PostMapping("/{id}/revoke")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable("id") UUID id) {
        clientAppService.revoke(id);
    }
}
