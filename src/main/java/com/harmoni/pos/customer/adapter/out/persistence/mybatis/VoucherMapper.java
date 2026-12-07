package com.harmoni.pos.customer.adapter.out.persistence.mybatis;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.VoucherEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Mapper
public interface VoucherMapper {

    Optional<VoucherEntity> findByCode(@Param("code") String code);

    List<VoucherEntity> findByCustomerId(@Param("customerId") long customerId);

    List<VoucherEntity> findByCustomerIdAndStatus(@Param("customerId") long customerId,
                                                  @Param("status") String status);

    int reserve(@Param("code") String code, @Param("orderKey") String orderKey);

    int release(@Param("code") String code, @Param("orderKey") String orderKey);

    int insert(VoucherEntity entity);

    int update(VoucherEntity entity);

    int countRedemptionByOrderId(@Param("orderId") int orderId);

    int insertRedemption(@Param("voucherId") long voucherId, @Param("orderId") int orderId);

    long countByCampaignAndStatus(@Param("campaignId") long campaignId,
                                  @Param("status") String status);

    long countByCampaign(@Param("campaignId") long campaignId);

    long countRedeemedCustomers(@Param("campaignId") long campaignId);

    BigDecimal revenueByCampaign(@Param("campaignId") long campaignId);

    long countRecentByCustomer(@Param("customerId") long customerId,
                               @Param("since") Instant since);

    List<Long> findCustomerIdsByCampaign(@Param("campaignId") long campaignId,
                                         @Param("limit") int limit);
}
