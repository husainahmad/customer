package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * One customer row in an at-risk or lapsed audience. Deliberately omits phone and
 * email so AI/MCP output never includes personal data.
 */
public record RetentionCustomer(
        long customerId,
        Integer brandId,
        String segment,
        Instant lastVisitAt,
        int visitCount,
        BigDecimal totalSpend,
        BigDecimal avgOrderValue,
        BigDecimal churnScore,
        long daysSinceLastVisit) {
}
