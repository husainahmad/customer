package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.Campaign;

import java.time.Instant;

public record CampaignResponse(Long id, String code, String name, String type, String status,
                               Instant startAt, Instant endAt) {

    public static CampaignResponse from(Campaign campaign) {
        return new CampaignResponse(campaign.getId(), campaign.getCode(), campaign.getName(),
                campaign.getType().name(), campaign.getStatus().name(),
                campaign.getStartAt(), campaign.getEndAt());
    }
}
