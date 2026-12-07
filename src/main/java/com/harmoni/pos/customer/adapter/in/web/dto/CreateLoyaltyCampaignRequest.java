package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.CreateLoyaltyCampaignCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateLoyaltyCampaignRequest(@NotBlank String code,
                                           @NotBlank String name,
                                           Integer brandId,
                                           @NotBlank String discountType,
                                           @NotNull @DecimalMin("0.01") BigDecimal discountValue,
                                           @Min(1) int threshold,
                                           Instant startAt,
                                           Instant endAt) {

    public CreateLoyaltyCampaignCommand toCommand() {
        return new CreateLoyaltyCampaignCommand(code, name, brandId, discountType,
                discountValue, threshold, startAt, endAt);
    }
}
