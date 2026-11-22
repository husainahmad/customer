package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignType;

import java.time.Instant;
import java.util.List;

public record CreateCampaignCommand(String code, String name, CampaignType type,
                                    Instant startAt, Instant endAt, List<CampaignRule> rules) {
}
