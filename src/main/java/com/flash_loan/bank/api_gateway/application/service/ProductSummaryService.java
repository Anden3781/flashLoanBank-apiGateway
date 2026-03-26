package com.flash_loan.bank.api_gateway.application.service;

import com.flash_loan.bank.api_gateway.domain.model.ProductSummary;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSummaryService {

    private final WebClient.Builder webClientBuilder;
    private final ReactiveRedisTemplate<String, ProductSummary> redisTemplate;

    @Value("${services.account.url:http://account-service:8082}")
    private String accountServiceUrl;

    @Value("${services.credit.url:http://credit-service:8083}")
    private String creditServiceUrl;

    @Value("${services.card.url:http://card-service:8085}")
    private String cardServiceUrl;

    private static final String CACHE_KEY_PREFIX = "summary:";

    public Single<ProductSummary> getConsolidatedSummary(String customerId) {
        String cacheKey = CACHE_KEY_PREFIX + customerId;
        log.info("Fetching consolidated summary for customer: {}", customerId);

        return Flowable.fromPublisher(redisTemplate.opsForValue().get(cacheKey))
                .doOnNext(cached -> log.info("Cache hit for customer: {}", customerId))
                .switchIfEmpty(fetchFromServices(customerId)
                        .flatMap(summary -> Flowable.fromPublisher(
                                redisTemplate.opsForValue().set(cacheKey, summary, Duration.ofMinutes(10))
                                        .thenReturn(summary)
                        )))
                .firstOrError();
    }

    private Flowable<ProductSummary> fetchFromServices(String customerId) {
        log.info("Cache miss for customer: {}. Fetching from microservices.", customerId);
        Flowable<List<Object>> accountsFlow = fetchList(accountServiceUrl + "/api/v1/accounts/customer/" + customerId);
        Flowable<List<Object>> creditsFlow = fetchList(creditServiceUrl + "/api/v1/credits/customer/" + customerId);
        Flowable<List<Object>> cardsFlow = fetchList(cardServiceUrl + "/api/v1/cards/customer/" + customerId);

        return Flowable.zip(accountsFlow, creditsFlow, cardsFlow, (accounts, credits, cards) ->
                ProductSummary.builder()
                        .customerId(customerId)
                        .accounts(accounts)
                        .credits(credits)
                        .cards(cards)
                        .build()
        );
    }

    private Flowable<List<Object>> fetchList(String url) {
        return Flowable.fromPublisher(
            webClientBuilder.build()
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(Object.class)
                .collectList()
                .onErrorResume(e -> {
                    log.error("Error fetching from {}: {}", url, e.getMessage());
                    return Mono.just(Collections.emptyList());
                })
        );
    }
}
