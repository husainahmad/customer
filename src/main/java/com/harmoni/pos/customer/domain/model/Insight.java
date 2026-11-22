package com.harmoni.pos.customer.domain.model;

import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
public class Insight {

    Long id;
    Long customerId;
    InsightType type;
    String title;
    String body;
    BigDecimal confidence;
    Instant generatedAt;

    public static Insight of(Long customerId, InsightType type, String title, String body,
                             BigDecimal confidence, Instant generatedAt) {
        return new Insight(null, customerId, type, title, body, confidence, generatedAt);
    }
}
