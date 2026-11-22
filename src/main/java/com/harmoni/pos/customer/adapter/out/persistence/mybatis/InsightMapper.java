package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.InsightEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InsightMapper {

    int insert(InsightEntity entity);

    List<InsightEntity> findByCustomerId(@Param("customerId") long customerId);
}
