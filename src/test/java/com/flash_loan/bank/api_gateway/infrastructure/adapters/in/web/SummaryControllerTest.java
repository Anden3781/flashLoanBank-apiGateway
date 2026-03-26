package com.flash_loan.bank.api_gateway.infrastructure.adapters.in.web;

import com.flash_loan.bank.api_gateway.application.service.ProductSummaryService;
import com.flash_loan.bank.api_gateway.domain.model.ProductSummary;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SummaryControllerTest {

    @Mock
    private ProductSummaryService summaryService;

    @Test
    void getConsolidatedSummary_ShouldReturnFromService() {
        SummaryController controller = new SummaryController(summaryService);
        ProductSummary summary = ProductSummary.builder().customerId("cust-9").build();
        when(summaryService.getConsolidatedSummary(anyString())).thenReturn(Single.just(summary));

        ProductSummary result = controller.getConsolidatedSummary("cust-9").blockingGet();
        assertThat(result).isEqualTo(summary);
    }
}
