package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.RetentionCohort;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import com.harmoni.pos.customer.domain.model.RetentionOverview;
import com.harmoni.pos.customer.domain.model.RetentionSegmentSummary;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface RetentionRepository {

    RetentionOverview overview(Integer brandId, Integer storeId, Instant from, Instant to,
                               int atRiskDays, int lapsedDays);

    List<RetentionSegmentSummary> segmentDistribution(Integer brandId, Integer storeId);

    List<RetentionCohort> cohorts(Integer brandId, Instant from, Instant to);

    List<RetentionCustomer> retentionCustomers(RetentionFilter filter, boolean optInOnly);

    long countRetentionCustomers(RetentionFilter filter, boolean optInOnly);

    BigDecimal redemptionRate(Integer brandId, Instant since);
}
