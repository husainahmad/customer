package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.Min;

public record RedeemPointsRequest(@Min(1) int points) {
}
