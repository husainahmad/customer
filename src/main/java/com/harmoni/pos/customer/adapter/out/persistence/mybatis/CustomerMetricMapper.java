package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerMetricEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface CustomerMetricMapper {

    Optional<CustomerMetricEntity> findByCustomerId(@Param("customerId") long customerId);

    int insert(CustomerMetricEntity entity);

    int update(CustomerMetricEntity entity);
}
