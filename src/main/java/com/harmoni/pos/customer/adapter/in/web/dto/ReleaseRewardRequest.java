package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReleaseRewardRequest(@NotBlank String orderKey) {
}
