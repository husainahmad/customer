package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.RetentionOverview;

import java.time.Instant;

public interface GetRetentionOverviewUseCase {

    RetentionOverview overview(Integer brandId, Integer storeId, Instant from, Instant to);
}
