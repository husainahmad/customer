package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.service.LoyaltyRewardService;

import java.math.BigDecimal;
import java.time.Instant;

public record LoyaltyRewardResponse(String code, long campaignId, String campaignName,
                                    String discountType, BigDecimal discountValue,
                                    Instant expiresAt, String status) {

    public static LoyaltyRewardResponse from(LoyaltyRewardService.Reward reward) {
        return new LoyaltyRewardResponse(reward.voucher().getCode(), reward.campaign().getId(),
                reward.campaign().getName(), reward.campaign().getDiscountType(),
                reward.campaign().getDiscountValue(), reward.voucher().getExpiresAt(),
                reward.voucher().getStatus().name());
    }
}
