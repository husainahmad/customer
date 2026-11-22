package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.InsightType;

import java.math.BigDecimal;
import java.time.Instant;

public record RecordAiInsightCommand(Long customerId, InsightType type, String title, String body,
                                     BigDecimal confidence, Instant generatedAt) {
}
