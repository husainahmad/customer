package com.harmoni.pos.customer.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record IssueVoucherRequest(@NotNull Long customerId) {
}
