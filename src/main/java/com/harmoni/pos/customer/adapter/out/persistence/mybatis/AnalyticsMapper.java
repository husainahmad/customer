package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.SalesAggregateEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;

@Mapper
public interface AnalyticsMapper {

    SalesAggregateEntity salesSummary(@Param("from") Instant from, @Param("to") Instant to);
}
