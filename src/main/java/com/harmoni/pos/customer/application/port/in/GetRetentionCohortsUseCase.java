package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.RetentionCohort;

import java.time.Instant;
import java.util.List;

public interface GetRetentionCohortsUseCase {

    List<RetentionCohort> cohorts(Integer brandId, Instant from, Instant to);
}
