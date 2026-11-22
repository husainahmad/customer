package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LinkCustomerIdentityRequest(@NotBlank String provider,
                                          @NotBlank String externalId,
                                          @NotNull Long customerId) {
}
