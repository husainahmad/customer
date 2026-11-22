package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.LoyaltyTransactionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LoyaltyTransactionMapper {

    int insert(LoyaltyTransactionEntity entity);

    List<LoyaltyTransactionEntity> findByAccountIdOrderByCreatedAtDesc(@Param("accountId") long accountId);

    int countByOrderIdAndType(@Param("orderId") int orderId, @Param("type") String type);
}
