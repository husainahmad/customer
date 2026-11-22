package com.harmoni.pos.customer.domain.exception;

public class CustomerMetricNotFoundException extends RuntimeException {

    public CustomerMetricNotFoundException(long customerId) {
        super("Customer metrics not found for customer " + customerId);
    }
}
