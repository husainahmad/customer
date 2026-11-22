package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.LoyaltyAccountEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface LoyaltyAccountMapper {

    Optional<LoyaltyAccountEntity> findByCustomerId(@Param("customerId") long customerId);

    int insert(LoyaltyAccountEntity entity);

    int update(LoyaltyAccountEntity entity);
}
