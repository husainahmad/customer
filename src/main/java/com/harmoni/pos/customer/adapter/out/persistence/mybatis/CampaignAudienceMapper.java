package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CampaignAudienceEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface CampaignAudienceMapper {

    int insert(CampaignAudienceEntity entity);

    Optional<CampaignAudienceEntity> findById(@Param("id") long id);

    int approve(@Param("id") long id, @Param("approvedBy") String approvedBy);

    int markIssued(@Param("id") long id);
}
