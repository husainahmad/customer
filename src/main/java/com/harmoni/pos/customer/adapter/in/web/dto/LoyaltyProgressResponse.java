package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.service.LoyaltyRewardService;

import java.time.Instant;

public record LoyaltyProgressResponse(long campaignId, String campaignName, int paidCount,
                                      int threshold, Instant lastRewardAt) {

    public static LoyaltyProgressResponse from(LoyaltyRewardService.Progress row) {
        return new LoyaltyProgressResponse(row.campaign().getId(), row.campaign().getName(),
                row.progress().getPaidCount(), row.threshold(),
                row.progress().getLastRewardAt());
    }
}
