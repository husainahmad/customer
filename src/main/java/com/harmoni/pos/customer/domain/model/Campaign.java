package com.harmoni.pos.customer.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
public class Campaign {

    private final Long id;
    private final String code;
    private final String name;
    private final CampaignType type;
    private final CampaignStatus status;
    private final Integer brandId;
    private final String discountType;
    private final BigDecimal discountValue;
    private final Instant startAt;
    private final Instant endAt;

    public Campaign(Long id, String code, String name, CampaignType type, CampaignStatus status,
                    Instant startAt, Instant endAt) {
        this(id, code, name, type, status, 1, null, null, startAt, endAt);
    }

    public Campaign(Long id, String code, String name, CampaignType type, CampaignStatus status,
                    Integer brandId, String discountType, BigDecimal discountValue,
                    Instant startAt, Instant endAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.status = status;
        this.brandId = brandId;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    public static Campaign create(String code, String name, CampaignType type,
                                  Instant startAt, Instant endAt) {
        return create(code, name, type, 1, null, null, startAt, endAt);
    }

    public static Campaign create(String code, String name, CampaignType type, Integer brandId,
                                  String discountType, BigDecimal discountValue,
                                  Instant startAt, Instant endAt) {
        return new Campaign(null, code, name, type, CampaignStatus.DRAFT, brandId,
                discountType, discountValue, startAt, endAt);
    }

    public Campaign activate() {
        return new Campaign(id, code, name, type, CampaignStatus.ACTIVE, brandId,
                discountType, discountValue, startAt, endAt);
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

    public boolean belongsToBrand(Integer otherBrandId) {
        return brandId != null && brandId.equals(otherBrandId);
    }
}
