package com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetentionOverviewRow {
    private long totalCustomers;
    private long repeatCustomers;
    private double avgVisits;
    private long atRiskCustomers;
    private long lapsedCustomers;
    private BigDecimal revenueAtRisk;
}
