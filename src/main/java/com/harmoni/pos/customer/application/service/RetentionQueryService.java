package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.GetRetentionCohortsUseCase;
import com.harmoni.pos.customer.application.port.in.GetRetentionOverviewUseCase;
import com.harmoni.pos.customer.application.port.in.GetRetentionSegmentsUseCase;
import com.harmoni.pos.customer.application.port.in.ListRetentionCustomersUseCase;
import com.harmoni.pos.customer.application.port.in.PageResult;
import com.harmoni.pos.customer.application.port.out.RetentionRepository;
import com.harmoni.pos.customer.config.RetentionProperties;
import com.harmoni.pos.customer.domain.model.RetentionCohort;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import com.harmoni.pos.customer.domain.model.RetentionOverview;
import com.harmoni.pos.customer.domain.model.RetentionSegmentSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetentionQueryService implements GetRetentionOverviewUseCase,
        GetRetentionSegmentsUseCase, GetRetentionCohortsUseCase, ListRetentionCustomersUseCase {

    private final RetentionRepository retention;
    private final RetentionProperties properties;

    @Override
    public RetentionOverview overview(Integer brandId, Integer storeId, Instant from, Instant to) {
        Integer brand = requireBrand(brandId);
        Instant end = to == null ? Instant.now() : to;
        Instant start = from == null ? end.minus(Duration.ofDays(30)) : from;
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("from must be before to");
        }
        return retention.overview(brand, storeId, start, end,
                properties.getAtRiskDays(), properties.getLapsedDays());
    }

    @Override
    public List<RetentionSegmentSummary> segments(Integer brandId, Integer storeId) {
        return retention.segmentDistribution(requireBrand(brandId), storeId);
    }

    @Override
    public List<RetentionCohort> cohorts(Integer brandId, Instant from, Instant to) {
        Integer brand = requireBrand(brandId);
        Instant end = to == null ? Instant.now() : to;
        Instant start = from == null ? end.minus(Duration.ofDays(180)) : from;
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("from must be before to");
        }
        return retention.cohorts(brand, start, end);
    }

    @Override
    public PageResult<RetentionCustomer> customers(RetentionFilter filter, boolean optInOnly) {
        RetentionFilter safe = RetentionFilter.of(requireBrand(filter.brandId()), filter.storeId(),
                filter.segment(), filter.inactiveDays(), filter.minSpend(),
                filter.page(), filter.size());
        List<RetentionCustomer> content = retention.retentionCustomers(safe, optInOnly);
        long total = retention.countRetentionCustomers(safe, optInOnly);
        return new PageResult<>(content, total, safe.page(), safe.size());
    }

    private Integer requireBrand(Integer brandId) {
        if (brandId == null || brandId < 1) {
            throw new IllegalArgumentException("brandId is required and must be positive");
        }
        return brandId;
    }
}
