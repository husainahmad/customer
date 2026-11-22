package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CampaignRuleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CampaignRuleMapper {

    int insert(CampaignRuleEntity entity);

    List<CampaignRuleEntity> findByCampaignId(@Param("campaignId") long campaignId);
}
