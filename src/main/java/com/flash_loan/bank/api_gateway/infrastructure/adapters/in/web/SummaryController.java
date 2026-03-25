package com.flash_loan.bank.api_gateway.infrastructure.adapters.in.web;

import com.flash_loan.bank.api_gateway.application.service.ProductSummaryService;
import com.flash_loan.bank.api_gateway.domain.model.ProductSummary;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final ProductSummaryService summaryService;

    @GetMapping("/customer/{customerId}")
    public Single<ProductSummary> getConsolidatedSummary(@PathVariable String customerId) {
        return summaryService.getConsolidatedSummary(customerId);
    }
}
