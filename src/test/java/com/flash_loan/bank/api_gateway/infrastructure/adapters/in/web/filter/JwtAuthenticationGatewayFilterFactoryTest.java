package com.flash_loan.bank.api_gateway.infrastructure.adapters.in.web.filter;

import com.flash_loan.bank.api_gateway.infrastructure.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationGatewayFilterFactoryTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private GatewayFilterChain chain;

    private JwtAuthenticationGatewayFilterFactory filterFactory;

    @BeforeEach
    void setUp() {
        filterFactory = new JwtAuthenticationGatewayFilterFactory(jwtUtil);
    }

    @Test
    void apply_NoAuthHeader_ReturnsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/test").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        GatewayFilter filter = filterFactory.apply(new JwtAuthenticationGatewayFilterFactory.Config());

        Mono<Void> result = filter.filter(exchange, chain);

        StepVerifier.create(result).verifyComplete();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void apply_InvalidAuthHeader_ReturnsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/test")
                .header(HttpHeaders.AUTHORIZATION, "InvalidHeader")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        GatewayFilter filter = filterFactory.apply(new JwtAuthenticationGatewayFilterFactory.Config());

        Mono<Void> result = filter.filter(exchange, chain);

        StepVerifier.create(result).verifyComplete();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void apply_TokenExpired_ReturnsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer expired-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        GatewayFilter filter = filterFactory.apply(new JwtAuthenticationGatewayFilterFactory.Config());

        when(jwtUtil.isTokenExpired(anyString())).thenReturn(true);

        Mono<Void> result = filter.filter(exchange, chain);

        StepVerifier.create(result).verifyComplete();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void apply_ValidToken_ContinuesChain() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        GatewayFilter filter = filterFactory.apply(new JwtAuthenticationGatewayFilterFactory.Config());

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("user-123");

        when(jwtUtil.isTokenExpired(anyString())).thenReturn(false);
        when(jwtUtil.getAllClaimsFromToken(anyString())).thenReturn(claims);
        when(chain.filter(any())).thenReturn(Mono.empty());

        Mono<Void> result = filter.filter(exchange, chain);

        StepVerifier.create(result).verifyComplete();
        verify(chain).filter(any());
    }

    @Test
    void apply_InvalidToken_ReturnsUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        GatewayFilter filter = filterFactory.apply(new JwtAuthenticationGatewayFilterFactory.Config());

        when(jwtUtil.isTokenExpired(anyString())).thenThrow(new RuntimeException("Invalid token"));

        Mono<Void> result = filter.filter(exchange, chain);

        StepVerifier.create(result).verifyComplete();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
