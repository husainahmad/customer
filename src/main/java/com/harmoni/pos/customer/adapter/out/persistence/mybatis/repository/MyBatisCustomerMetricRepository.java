package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CustomerMetricMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerMetricEntity;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisCustomerMetricRepository implements CustomerMetricRepository {

    private final CustomerMetricMapper mapper;

    @Override
    public Optional<CustomerMetric> findByCustomerId(long customerId) {
        return mapper.findByCustomerId(customerId).map(this::toDomain);
    }

    @Override
    public CustomerMetric save(CustomerMetric metric) {
        CustomerMetricEntity entity = toEntity(metric);
        if (entity.getId() == null) {
            mapper.insert(entity);
        } else {
            mapper.update(entity);
        }
        return mapper.findByCustomerId(metric.getCustomerId())
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException(
                        "Customer metric not found after save: customer " + metric.getCustomerId()));
    }

    @Override
    public List<CustomerMetric> findAll(int offset, int limit) {
        return mapper.findAllWithBrand(Math.max(1, Math.min(limit, 1000)), Math.max(0, offset))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private static CustomerMetricEntity toEntity(CustomerMetric metric) {
        return CustomerMetricEntity.builder()
                .id(metric.getId())
                .customerId(metric.getCustomerId())
                .totalSpend(metric.getTotalSpend())
                .visitCount(metric.getVisitCount())
                .avgOrderValue(metric.getAvgOrderValue())
                .lastVisitAt(metric.getLastVisitAt())
                .favoriteCategoryId(metric.getFavoriteCategoryId())
                .churnScore(metric.getChurnScore())
                .build();
    }

    private CustomerMetric toDomain(CustomerMetricEntity entity) {
        return new CustomerMetric(entity.getId(), entity.getCustomerId(), entity.getTotalSpend(),
                entity.getVisitCount(), entity.getAvgOrderValue(), entity.getLastVisitAt(),
                entity.getFavoriteCategoryId(), entity.getChurnScore());
    }
}
