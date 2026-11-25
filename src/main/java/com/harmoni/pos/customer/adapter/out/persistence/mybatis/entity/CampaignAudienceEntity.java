package com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignAudienceEntity {
    private Long id;
    private Long campaignId;
    private Integer brandId;
    private String filterJson;
    private int audienceSize;
    private int expectedRedemptions;
    private BigDecimal discountExposure;
    private String status;
    private String createdBy;
    private String approvedBy;
    private Instant approvedAt;
    private Instant createdAt;
}
