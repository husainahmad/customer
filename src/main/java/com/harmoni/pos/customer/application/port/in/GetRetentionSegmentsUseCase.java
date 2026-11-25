package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.RetentionSegmentSummary;

import java.util.List;

public interface GetRetentionSegmentsUseCase {

    List<RetentionSegmentSummary> segments(Integer brandId, Integer storeId);
}
