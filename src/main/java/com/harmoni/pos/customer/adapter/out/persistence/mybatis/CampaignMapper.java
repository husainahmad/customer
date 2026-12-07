package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CampaignEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Mapper
public interface CampaignMapper {

    Optional<CampaignEntity> findById(@Param("id") long id);

    List<CampaignEntity> findRunningAt(@Param("instant") Instant instant, @Param("status") String status);

    List<CampaignEntity> findByBrand(@Param("brandId") Integer brandId, @Param("limit") int limit);

    List<CampaignEntity> findAll(@Param("limit") int limit);

    int insert(CampaignEntity entity);

    int update(CampaignEntity entity);
}
