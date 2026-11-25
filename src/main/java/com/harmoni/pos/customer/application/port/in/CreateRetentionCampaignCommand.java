package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CampaignType;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateRetentionCampaignCommand(String code, String name, CampaignType type,
                                             Integer brandId, String discountType,
                                             BigDecimal discountValue,
                                             Instant startAt, Instant endAt) {
}
