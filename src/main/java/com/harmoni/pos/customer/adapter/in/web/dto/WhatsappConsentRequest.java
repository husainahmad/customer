package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record WhatsappConsentRequest(@NotNull Boolean optIn) {
}
