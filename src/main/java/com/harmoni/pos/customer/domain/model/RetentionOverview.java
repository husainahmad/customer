package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Aggregate retention view for one brand (optionally one store) over a period.
 */
public record RetentionOverview(
        Integer brandId,
        Integer storeId,
        Instant from,
        Instant to,
        long totalCustomers,
        long newCustomers,
        long returningCustomers,
        long atRiskCustomers,
        long lapsedCustomers,
        double repeatRate,
        double avgVisits,
        BigDecimal revenueAtRisk,
        double reactivationRate) {
}
