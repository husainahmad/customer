package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CustomerTokenRequest(@NotNull Long customerId,
                                   @NotBlank @Pattern(regexp = "^[0-9 +()-]{6,30}$") String phone) {
}
