package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CustomerMetric;

import java.util.Optional;

public interface CustomerMetricRepository {

    Optional<CustomerMetric> findByCustomerId(long customerId);

    CustomerMetric save(CustomerMetric metric);
}
