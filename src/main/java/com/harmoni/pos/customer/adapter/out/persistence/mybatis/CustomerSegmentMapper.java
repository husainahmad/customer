package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerSegmentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.Optional;

@Mapper
public interface CustomerSegmentMapper {

    Optional<CustomerSegmentEntity> findByCustomerId(@Param("customerId") long customerId);

    Optional<CustomerSegmentEntity> findByCustomerIdAndCode(
            @Param("customerId") long customerId, @Param("segmentCode") String segmentCode);

    Optional<CustomerSegmentEntity> findSpendByCustomerId(@Param("customerId") long customerId);

    int insert(CustomerSegmentEntity entity);

    int update(CustomerSegmentEntity entity);

    int softDeleteByCustomerAndCodes(@Param("customerId") long customerId,
                                     @Param("codes") Collection<String> codes);
}
