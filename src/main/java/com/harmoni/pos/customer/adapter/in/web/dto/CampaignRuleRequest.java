package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.CampaignRuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CampaignRuleRequest(@NotNull CampaignRuleType ruleType, @NotBlank String ruleValue) {
}
