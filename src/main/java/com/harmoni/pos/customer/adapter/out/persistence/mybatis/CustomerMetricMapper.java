package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerMetricEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CustomerMetricMapper {

    Optional<CustomerMetricEntity> findByCustomerId(@Param("customerId") long customerId);

    int insert(CustomerMetricEntity entity);

    int update(CustomerMetricEntity entity);

    List<CustomerMetricEntity> findAllWithBrand(@Param("limit") int limit,
                                                @Param("offset") int offset);
}
