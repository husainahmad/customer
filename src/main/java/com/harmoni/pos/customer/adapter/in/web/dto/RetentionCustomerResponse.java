package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.RetentionCustomer;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Audience row shown to operators. Phone and email are intentionally excluded.
 */
public record RetentionCustomerResponse(long customerId, Integer brandId, String segment,
                                        Instant lastVisitAt, int visitCount,
                                        BigDecimal totalSpend, BigDecimal avgOrderValue,
                                        BigDecimal churnScore, long daysSinceLastVisit) {

    public static RetentionCustomerResponse from(RetentionCustomer c) {
        return new RetentionCustomerResponse(c.customerId(), c.brandId(), c.segment(),
                c.lastVisitAt(), c.visitCount(), c.totalSpend(), c.avgOrderValue(),
                c.churnScore(), c.daysSinceLastVisit());
    }
}
