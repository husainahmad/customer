package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.LoyaltyProgressEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface LoyaltyProgressMapper {

    Optional<LoyaltyProgressEntity> find(@Param("customerId") long customerId,
                                         @Param("campaignId") long campaignId);

    List<LoyaltyProgressEntity> findByCustomerId(@Param("customerId") long customerId);

    int insert(LoyaltyProgressEntity entity);

    int update(LoyaltyProgressEntity entity);
}
