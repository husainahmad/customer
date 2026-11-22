package com.harmoni.pos.customer.domain.model;

import lombok.Value;

import java.time.Instant;

@Value
public class Visit {

    Long id;
    Long customerId;
    Integer storeId;
    String visitToken;
    Instant startedAt;
    Instant endedAt;

    public static Visit forOrder(long customerId, Integer storeId, Integer orderId, Instant startedAt) {
        return new Visit(null, customerId, storeId, "order-" + orderId, startedAt, null);
    }
}
