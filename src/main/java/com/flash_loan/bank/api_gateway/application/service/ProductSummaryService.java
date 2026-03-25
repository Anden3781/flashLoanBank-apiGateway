package com.flash_loan.bank.api_gateway.application.service;

import com.flash_loan.bank.api_gateway.domain.model.ProductSummary;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSummaryService {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.account.url:http://account-service:8082}")
    private String accountServiceUrl;

    @Value("${services.credit.url:http://credit-service:8084}")
    private String creditServiceUrl;

    @Value("${services.card.url:http://card-service:8085}")
    private String cardServiceUrl;

    public Single<ProductSummary> getConsolidatedSummary(String customerId) {
        log.info("Fetching consolidated summary for customer: {}", customerId);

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
        ).firstOrError();
    }

    private Flowable<List<Object>> fetchList(String url) {
        return Flowable.fromPublisher(
            webClientBuilder.build()
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(Object.class)
                .collectList()
                .onErrorReturn(e -> {
                    log.error("Error fetching from {}: {}", url, e.getMessage());
                    return Collections.emptyList();
                })
        );
    }
}
