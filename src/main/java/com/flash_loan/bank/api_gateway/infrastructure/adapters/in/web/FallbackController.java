package com.flash_loan.bank.api_gateway.infrastructure.adapters.in.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import java.util.Map;

@RestController
public class FallbackController {

    @GetMapping("/fallback")
    public Mono<Map<String, String>> fallback() {
        return Mono.just(Map.of(
            "status", "error",
            "message", "Servicio temporalmente no disponible, reintente en unos segundos"
        ));
    }
}
