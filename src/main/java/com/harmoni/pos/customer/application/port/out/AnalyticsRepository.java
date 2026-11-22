package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.SalesSummary;

import java.time.Instant;

public interface AnalyticsRepository {

    SalesSummary salesSummary(Instant from, Instant to);
}
