package com.flash_loan.bank.api_gateway.infrastructure.adapters.in.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping(value = "/fallback", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<Map<String, String>> fallback() {
        return Mono.just(Map.of(
            "status", "error",
            "message", "Servicio temporalmente no disponible, reintente en unos segundos"
        ));
    }
}
