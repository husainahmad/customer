package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PreviewAudienceRequest(@NotNull Long campaignId, Integer brandId, Integer storeId,
                                     String segment, Integer inactiveDays, BigDecimal minSpend,
                                     Integer page, Integer size) {
}
