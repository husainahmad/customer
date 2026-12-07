package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.VoucherMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.VoucherEntity;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.domain.model.Voucher;
import com.harmoni.pos.customer.domain.model.VoucherStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisVoucherRepository implements VoucherRepository {

    private final VoucherMapper mapper;

    @Override
    public Voucher save(Voucher voucher) {
        VoucherEntity entity = toEntity(voucher);
        if (entity.getId() == null) {
            mapper.insert(entity);
        } else {
            mapper.update(entity);
        }
        return mapper.findByCode(entity.getCode())
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException("Voucher not found after save: " + voucher.getCode()));
    }

    @Override
    public Optional<Voucher> findByCode(String code) {
        return mapper.findByCode(code).map(this::toDomain);
    }

    @Override
    public List<Voucher> findByCustomerId(long customerId) {
        return mapper.findByCustomerId(customerId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Voucher> findByCustomerIdAndStatus(long customerId, String status) {
        return mapper.findByCustomerIdAndStatus(customerId, status).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public boolean reserve(String code, String orderKey) {
        return mapper.reserve(code, orderKey) > 0;
    }

    @Override
    public boolean release(String code, String orderKey) {
        return mapper.release(code, orderKey) > 0;
    }

    @Override
    public boolean existsRedemptionByOrderId(int orderId) {
        return mapper.countRedemptionByOrderId(orderId) > 0;
    }

    @Override
    public void recordRedemption(long voucherId, int orderId) {
        mapper.insertRedemption(voucherId, orderId);
    }

    @Override
    public long countByCampaignAndStatus(long campaignId, String status) {
        return mapper.countByCampaignAndStatus(campaignId, status);
    }

    @Override
    public long countByCampaign(long campaignId) {
        return mapper.countByCampaign(campaignId);
    }

    @Override
    public long countRedeemedCustomers(long campaignId) {
        return mapper.countRedeemedCustomers(campaignId);
    }

    @Override
    public BigDecimal revenueByCampaign(long campaignId) {
        BigDecimal revenue = mapper.revenueByCampaign(campaignId);
        return revenue == null ? BigDecimal.ZERO : revenue;
    }

    @Override
    public long countRecentByCustomer(long customerId, Instant since) {
        return mapper.countRecentByCustomer(customerId, since);
    }

    @Override
    public List<Long> findCustomerIdsByCampaign(long campaignId, int limit) {
        return mapper.findCustomerIdsByCampaign(campaignId, limit);
    }

    private static VoucherEntity toEntity(Voucher voucher) {
        return VoucherEntity.builder()
                .id(voucher.getId())
                .code(voucher.getCode())
                .campaignId(voucher.getCampaignId())
                .customerId(voucher.getCustomerId())
                .status(voucher.getStatus().name())
                .expiresAt(voucher.getExpiresAt())
                .redeemedAt(voucher.getRedeemedAt())
                .build();
    }

    private Voucher toDomain(VoucherEntity entity) {
        return new Voucher(entity.getId(), entity.getCode(), entity.getCampaignId(),
                entity.getCustomerId(), VoucherStatus.valueOf(entity.getStatus()),
                entity.getExpiresAt(), entity.getRedeemedAt());
    }
}
