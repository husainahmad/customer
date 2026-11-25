package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.CampaignAudience;

import java.math.BigDecimal;
import java.time.Instant;

public record CampaignAudienceResponse(Long id, Long campaignId, Integer brandId,
                                       int audienceSize, int expectedRedemptions,
                                       BigDecimal discountExposure, String status,
                                       Instant createdAt) {

    public static CampaignAudienceResponse from(CampaignAudience a) {
        return new CampaignAudienceResponse(a.getId(), a.getCampaignId(), a.getBrandId(),
                a.getAudienceSize(), a.getExpectedRedemptions(), a.getDiscountExposure(),
                a.getStatus(), a.getCreatedAt());
    }
}
