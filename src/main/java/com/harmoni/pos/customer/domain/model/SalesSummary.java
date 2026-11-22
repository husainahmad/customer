package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesSummary(long orderCount, BigDecimal totalRevenue, BigDecimal avgOrderValue,
                           Instant from, Instant to) {
}
