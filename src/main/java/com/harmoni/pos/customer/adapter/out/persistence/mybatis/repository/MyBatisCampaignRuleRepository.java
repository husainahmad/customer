package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CampaignRuleMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CampaignRuleEntity;
import com.harmoni.pos.customer.application.port.out.CampaignRuleRepository;
import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignRuleType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MyBatisCampaignRuleRepository implements CampaignRuleRepository {

    private final CampaignRuleMapper mapper;

    @Override
    public void insert(CampaignRule rule) {
        mapper.insert(CampaignRuleEntity.builder()
                .campaignId(rule.getCampaignId())
                .ruleType(rule.getRuleType().name())
                .ruleValue(rule.getRuleValue())
                .build());
    }

    @Override
    public List<CampaignRule> findByCampaignId(long campaignId) {
        return mapper.findByCampaignId(campaignId).stream()
                .map(entity -> new CampaignRule(entity.getId(), entity.getCampaignId(),
                        CampaignRuleType.valueOf(entity.getRuleType()), entity.getRuleValue()))
                .toList();
    }
}
