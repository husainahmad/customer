package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CampaignRule;

import java.util.List;

public interface CampaignRuleRepository {

    void insert(CampaignRule rule);

    List<CampaignRule> findByCampaignId(long campaignId);
}
