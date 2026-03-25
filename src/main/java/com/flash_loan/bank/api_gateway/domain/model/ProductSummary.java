package com.flash_loan.bank.api_gateway.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSummary {
    private String customerId;
    private List<Object> accounts;
    private List<Object> credits;
    private List<Object> cards;
}
