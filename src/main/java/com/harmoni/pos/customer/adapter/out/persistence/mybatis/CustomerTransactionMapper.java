package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerTransactionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface CustomerTransactionMapper {

    Optional<CustomerTransactionEntity> findByOrderId(@Param("orderId") Integer orderId);

    int insert(CustomerTransactionEntity entity);
}
