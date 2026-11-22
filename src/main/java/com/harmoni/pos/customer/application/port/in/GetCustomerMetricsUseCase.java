package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerMetric;

public interface GetCustomerMetricsUseCase {

    CustomerMetric getMetrics(long customerId);
}
