package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.CreateCampaignCommand;
import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public record CreateCampaignRequest(@NotBlank String code,
                                    @NotBlank String name,
                                    @NotNull CampaignType type,
                                    Instant startAt,
                                    Instant endAt,
                                    List<CampaignRuleRequest> rules) {

    public CreateCampaignCommand toCommand() {
        List<CampaignRule> domainRules = rules == null ? List.of()
                : rules.stream()
                        .map(rule -> CampaignRule.of(null, rule.ruleType(), rule.ruleValue()))
                        .toList();
        return new CreateCampaignCommand(code, name, type, startAt, endAt, domainRules);
    }
}
