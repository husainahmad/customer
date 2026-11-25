package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.RetentionMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionActivityRow;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionCustomerRow;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.RetentionOverviewRow;
import com.harmoni.pos.customer.application.port.out.RetentionRepository;
import com.harmoni.pos.customer.domain.model.RetentionCohort;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import com.harmoni.pos.customer.domain.model.RetentionOverview;
import com.harmoni.pos.customer.domain.model.RetentionSegmentSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class MyBatisRetentionRepository implements RetentionRepository {

    private final RetentionMapper mapper;

    @Override
    public RetentionOverview overview(Integer brandId, Integer storeId, Instant from, Instant to,
                                      int atRiskDays, int lapsedDays) {
        RetentionOverviewRow totals = mapper.overview(brandId, storeId, atRiskDays, lapsedDays);
        RetentionActivityRow activity = mapper.activity(brandId, storeId, from, to);
        long total = totals == null ? 0 : totals.getTotalCustomers();
        long repeat = totals == null ? 0 : totals.getRepeatCustomers();
        long prior = activity == null ? 0 : activity.getPriorCustomers();
        long returning = activity == null ? 0 : activity.getReturningCustomers();
        return new RetentionOverview(
                brandId,
                storeId,
                from,
                to,
                total,
                activity == null ? 0 : activity.getNewCustomers(),
                returning,
                totals == null ? 0 : totals.getAtRiskCustomers(),
                totals == null ? 0 : totals.getLapsedCustomers(),
                total == 0 ? 0 : (double) repeat / total,
                totals == null ? 0 : totals.getAvgVisits(),
                totals == null ? BigDecimal.ZERO : totals.getRevenueAtRisk(),
                prior == 0 ? 0 : (double) returning / prior);
    }

    @Override
    public List<RetentionSegmentSummary> segmentDistribution(Integer brandId, Integer storeId) {
        return mapper.segmentDistribution(brandId, storeId).stream()
                .map(row -> new RetentionSegmentSummary(row.getSegmentCode(),
                        row.getCustomerCount(), row.getRevenueAtRisk()))
                .toList();
    }

    @Override
    public List<RetentionCohort> cohorts(Integer brandId, Instant from, Instant to) {
        return mapper.cohorts(brandId, from, to).stream()
                .map(row -> new RetentionCohort(row.getCohortMonth(), row.getCustomers(),
                        row.getRetained(),
                        row.getCustomers() == 0 ? 0 : (double) row.getRetained() / row.getCustomers()))
                .toList();
    }

    @Override
    public List<RetentionCustomer> retentionCustomers(RetentionFilter filter, boolean optInOnly) {
        return mapper.retentionCustomers(filter.brandId(), filter.storeId(), filter.segment(),
                        filter.inactiveDays(), filter.minSpend(), optInOnly,
                        filter.size(), filter.offset())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public long countRetentionCustomers(RetentionFilter filter, boolean optInOnly) {
        return mapper.countRetentionCustomers(filter.brandId(), filter.storeId(), filter.segment(),
                filter.inactiveDays(), filter.minSpend(), optInOnly);
    }

    @Override
    public BigDecimal redemptionRate(Integer brandId, Instant since) {
        BigDecimal rate = mapper.redemptionRate(brandId, since);
        return rate == null ? BigDecimal.ZERO : rate;
    }

    private RetentionCustomer toDomain(RetentionCustomerRow row) {
        return new RetentionCustomer(row.getCustomerId(), row.getBrandId(), row.getSegment(),
                row.getLastVisitAt(), row.getVisitCount(), row.getTotalSpend(),
                row.getAvgOrderValue(), row.getChurnScore(), row.getDaysSinceLastVisit());
    }
}
