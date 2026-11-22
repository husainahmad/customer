package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.SalesSummary;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesSummaryResponse(long orderCount, BigDecimal totalRevenue, BigDecimal avgOrderValue,
                                   Instant from, Instant to) {

    public static SalesSummaryResponse from(SalesSummary summary) {
        return new SalesSummaryResponse(summary.orderCount(), summary.totalRevenue(),
                summary.avgOrderValue(), summary.from(), summary.to());
    }
}
