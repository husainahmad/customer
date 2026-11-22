package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.GetCustomerMetricsUseCase;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.domain.exception.CustomerMetricNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerGrowthQueryService implements GetCustomerMetricsUseCase {

    private final CustomerMetricRepository metrics;

    @Override
    public CustomerMetric getMetrics(long customerId) {
        return metrics.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerMetricNotFoundException(customerId));
    }
}
