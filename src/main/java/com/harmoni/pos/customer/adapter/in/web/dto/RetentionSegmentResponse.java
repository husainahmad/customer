package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.RetentionSegmentSummary;

import java.math.BigDecimal;

public record RetentionSegmentResponse(String segmentCode, long customerCount,
                                       BigDecimal revenueAtRisk) {

    public static RetentionSegmentResponse from(RetentionSegmentSummary s) {
        return new RetentionSegmentResponse(s.segmentCode(), s.customerCount(), s.revenueAtRisk());
    }
}
