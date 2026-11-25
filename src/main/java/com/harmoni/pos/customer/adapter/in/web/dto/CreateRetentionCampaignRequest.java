package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.CreateRetentionCampaignCommand;
import com.harmoni.pos.customer.domain.model.CampaignType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateRetentionCampaignRequest(@NotBlank String code,
                                             @NotBlank String name,
                                             @NotNull CampaignType type,
                                             @NotNull Integer brandId,
                                             String discountType,
                                             BigDecimal discountValue,
                                             Instant startAt,
                                             Instant endAt) {

    public CreateRetentionCampaignCommand toCommand() {
        return new CreateRetentionCampaignCommand(code, name, type, brandId, discountType,
                discountValue, startAt, endAt);
    }
}
