package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.Insight;

import java.math.BigDecimal;
import java.time.Instant;

public record InsightResponse(Long id, Long customerId, String type, String title, String body,
                              BigDecimal confidence, Instant generatedAt) {

    public static InsightResponse from(Insight insight) {
        return new InsightResponse(insight.getId(), insight.getCustomerId(), insight.getType().name(),
                insight.getTitle(), insight.getBody(), insight.getConfidence(), insight.getGeneratedAt());
    }
}
