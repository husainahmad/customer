package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;

public record RetentionSegmentSummary(String segmentCode, long customerCount,
                                      BigDecimal revenueAtRisk) {
}
