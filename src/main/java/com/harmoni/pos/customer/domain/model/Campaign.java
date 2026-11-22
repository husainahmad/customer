package com.harmoni.pos.customer.domain.model;

import lombok.Value;

import java.time.Instant;

@Value
public class Campaign {

    Long id;
    String code;
    String name;
    CampaignType type;
    CampaignStatus status;
    Instant startAt;
    Instant endAt;

    public static Campaign create(String code, String name, CampaignType type,
                                  Instant startAt, Instant endAt) {
        return new Campaign(null, code, name, type, CampaignStatus.DRAFT, startAt, endAt);
    }

    public Campaign activate() {
        return new Campaign(id, code, name, type, CampaignStatus.ACTIVE, startAt, endAt);
    }

    public boolean isRunningAt(Instant instant) {
        if (status != CampaignStatus.ACTIVE) {
            return false;
        }
        if (startAt != null && instant.isBefore(startAt)) {
            return false;
        }
        return endAt == null || !instant.isAfter(endAt);
    }
}
