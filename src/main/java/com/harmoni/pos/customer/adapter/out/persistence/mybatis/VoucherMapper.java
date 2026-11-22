package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.VoucherEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface VoucherMapper {

    Optional<VoucherEntity> findByCode(@Param("code") String code);

    List<VoucherEntity> findByCustomerId(@Param("customerId") long customerId);

    int insert(VoucherEntity entity);

    int update(VoucherEntity entity);

    int countRedemptionByOrderId(@Param("orderId") int orderId);

    int insertRedemption(@Param("voucherId") long voucherId, @Param("orderId") int orderId);
}
