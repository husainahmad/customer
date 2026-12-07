package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.Campaign;

import java.math.BigDecimal;
import java.time.Instant;

public record LoyaltyCampaignResponse(Long id, String code, String name, Integer brandId,
                                      String discountType, BigDecimal discountValue, int threshold,
                                      Instant startAt, Instant endAt, String status) {

    public static LoyaltyCampaignResponse from(Campaign campaign, int threshold) {
        return new LoyaltyCampaignResponse(campaign.getId(), campaign.getCode(), campaign.getName(),
                campaign.getBrandId(), campaign.getDiscountType(), campaign.getDiscountValue(),
                threshold, campaign.getStartAt(), campaign.getEndAt(), campaign.getStatus().name());
    }
}
