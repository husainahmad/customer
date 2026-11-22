package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.SalesSummary;

import java.time.Instant;

public interface GetSalesAnalyticsUseCase {

    SalesSummary sales(Instant from, Instant to);
}
