package com.flash_loan.bank.api_gateway.infrastructure.adapters.in.web;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FallbackControllerTest {

    @Test
    void fallback_ShouldReturnErrorPayload() {
        FallbackController controller = new FallbackController();
        Map<String, String> body = controller.fallback().block();
        assertThat(body.get("status")).isEqualTo("error");
        assertThat(body.get("message")).contains("temporalmente no disponible");
    }
}
