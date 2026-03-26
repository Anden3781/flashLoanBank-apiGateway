package com.flash_loan.bank.api_gateway.application.service;

import com.flash_loan.bank.api_gateway.domain.model.ProductSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductSummaryServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private WebClient.Builder webClientBuilder;

    @Mock
    private ReactiveRedisTemplate<String, ProductSummary> redisTemplate;
    @Mock
    private ReactiveValueOperations<String, ProductSummary> valueOps;

    private ProductSummaryService service;

    @BeforeEach
    void setUp() {
        service = new ProductSummaryService(webClientBuilder, redisTemplate);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    @Test
    void getConsolidatedSummary_CacheMiss_FetchesAndStores() {
        when(valueOps.get(anyString())).thenReturn(Mono.empty());
        when(valueOps.set(anyString(), any(ProductSummary.class), any(Duration.class)))
                .thenAnswer(inv -> Mono.just(true));

        when(webClientBuilder.build().get().uri(anyString()).retrieve().bodyToFlux(Object.class)
                .collectList()).thenReturn(Mono.just(Collections.emptyList()));

        ProductSummary summary = service.getConsolidatedSummary("cust-1").blockingGet();
        assertThat(summary.getCustomerId()).isEqualTo("cust-1");
        assertThat(summary.getAccounts()).isNotNull();
        verify(valueOps).set(startsWith("summary:"), any(ProductSummary.class), any(Duration.class));
    }

    @Test
    void getConsolidatedSummary_CacheHit_ReturnsCached() {
        ProductSummary cached = ProductSummary.builder()
                .customerId("cust-2")
                .accounts(Collections.emptyList())
                .credits(Collections.emptyList())
                .cards(Collections.emptyList())
                .build();
        when(valueOps.get(anyString())).thenReturn(Mono.just(cached));

        ProductSummary summary = service.getConsolidatedSummary("cust-2").blockingGet();
        assertThat(summary).isEqualTo(cached);
    }
}
