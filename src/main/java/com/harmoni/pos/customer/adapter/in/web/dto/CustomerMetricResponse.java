package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.CustomerMetric;

import java.math.BigDecimal;
import java.time.Instant;

public record CustomerMetricResponse(long customerId, BigDecimal totalSpend, int visitCount,
                                     BigDecimal avgOrderValue, Instant lastVisitAt,
                                     Integer favoriteCategoryId, String segment) {

    public static CustomerMetricResponse from(CustomerMetric metric) {
        return new CustomerMetricResponse(metric.getCustomerId(), metric.getTotalSpend(),
                metric.getVisitCount(), metric.getAvgOrderValue(), metric.getLastVisitAt(),
                metric.getFavoriteCategoryId(), metric.segment().getCode());
    }
}
