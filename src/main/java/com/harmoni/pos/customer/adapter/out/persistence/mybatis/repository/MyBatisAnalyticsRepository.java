package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.AnalyticsMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.SalesAggregateEntity;
import com.harmoni.pos.customer.application.port.out.AnalyticsRepository;
import com.harmoni.pos.customer.domain.model.SalesSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
@RequiredArgsConstructor
public class MyBatisAnalyticsRepository implements AnalyticsRepository {

    private final AnalyticsMapper mapper;

    @Override
    public SalesSummary salesSummary(Instant from, Instant to) {
        SalesAggregateEntity aggregate = mapper.salesSummary(from, to);
        return new SalesSummary(
                aggregate.getOrderCount() == null ? 0L : aggregate.getOrderCount(),
                aggregate.getTotalRevenue(),
                aggregate.getAvgOrderValue(),
                from, to);
    }
}
