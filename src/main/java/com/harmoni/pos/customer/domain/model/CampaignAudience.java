package com.harmoni.pos.customer.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A saved audience preview. {@code status} is PREVIEW until a human approves it;
 * only approved audiences may issue vouchers.
 */
@Getter
public class CampaignAudience {

    public static final String PREVIEW = "PREVIEW";
    public static final String APPROVED = "APPROVED";
    public static final String ISSUED = "ISSUED";
    public static final String REJECTED = "REJECTED";

    private final Long id;
    private final Long campaignId;
    private final Integer brandId;
    private final String filterJson;
    private final int audienceSize;
    private final int expectedRedemptions;
    private final BigDecimal discountExposure;
    private final String status;
    private final Instant createdAt;

    public CampaignAudience(Long id, Long campaignId, Integer brandId, String filterJson,
                            int audienceSize, int expectedRedemptions,
                            BigDecimal discountExposure, String status, Instant createdAt) {
        this.id = id;
        this.campaignId = campaignId;
        this.brandId = brandId;
        this.filterJson = filterJson;
        this.audienceSize = audienceSize;
        this.expectedRedemptions = expectedRedemptions;
        this.discountExposure = discountExposure;
        this.status = status;
        this.createdAt = createdAt;
    }

    public boolean isApprovable() {
        return PREVIEW.equals(status);
    }
}
