package com.harmoni.pos.customer.domain.model;

import lombok.Value;

@Value
public class CampaignRule {

    Long id;
    Long campaignId;
    CampaignRuleType ruleType;
    String ruleValue;

    public static CampaignRule of(Long campaignId, CampaignRuleType type, String value) {
        return new CampaignRule(null, campaignId, type, value);
    }
}
