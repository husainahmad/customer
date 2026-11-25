package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.CampaignPerformance;

import java.math.BigDecimal;

public record CampaignPerformanceResponse(long campaignId, long issued, long redeemed,
                                          double redemptionRate, BigDecimal revenue,
                                          long reactivatedCustomers) {

    public static CampaignPerformanceResponse from(CampaignPerformance p) {
        return new CampaignPerformanceResponse(p.campaignId(), p.issued(), p.redeemed(),
                p.redemptionRate(), p.revenue(), p.reactivatedCustomers());
    }
}
