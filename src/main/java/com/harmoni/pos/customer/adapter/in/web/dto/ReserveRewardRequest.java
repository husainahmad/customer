package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReserveRewardRequest(@NotNull Long customerId, @NotBlank String orderKey, Integer brandId) {
}
