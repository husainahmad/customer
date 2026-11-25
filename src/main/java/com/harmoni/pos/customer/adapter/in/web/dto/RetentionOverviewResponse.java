package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.RetentionOverview;

import java.math.BigDecimal;
import java.time.Instant;

public record RetentionOverviewResponse(Integer brandId, Integer storeId, Instant from, Instant to,
                                        long totalCustomers, long newCustomers,
                                        long returningCustomers, long atRiskCustomers,
                                        long lapsedCustomers, double repeatRate, double avgVisits,
                                        BigDecimal revenueAtRisk, double reactivationRate) {

    public static RetentionOverviewResponse from(RetentionOverview o) {
        return new RetentionOverviewResponse(o.brandId(), o.storeId(), o.from(), o.to(),
                o.totalCustomers(), o.newCustomers(), o.returningCustomers(), o.atRiskCustomers(),
                o.lapsedCustomers(), o.repeatRate(), o.avgVisits(), o.revenueAtRisk(),
                o.reactivationRate());
    }
}
