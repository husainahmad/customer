package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.LoyaltyProgressMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.LoyaltyProgressEntity;
import com.harmoni.pos.customer.application.port.out.LoyaltyProgressRepository;
import com.harmoni.pos.customer.domain.model.LoyaltyProgress;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisLoyaltyProgressRepository implements LoyaltyProgressRepository {

    private final LoyaltyProgressMapper mapper;

    @Override
    public Optional<LoyaltyProgress> find(long customerId, long campaignId) {
        return mapper.find(customerId, campaignId).map(this::toDomain);
    }

    @Override
    public List<LoyaltyProgress> findByCustomerId(long customerId) {
        return mapper.findByCustomerId(customerId).stream().map(this::toDomain).toList();
    }

    @Override
    public LoyaltyProgress save(LoyaltyProgress progress) {
        LoyaltyProgressEntity entity = toEntity(progress);
        if (entity.getId() == null) {
            mapper.insert(entity);
        } else {
            mapper.update(entity);
        }
        return mapper.find(progress.getCustomerId(), progress.getCampaignId())
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException(
                        "Loyalty progress not found after save: customer " + progress.getCustomerId()));
    }

    private static LoyaltyProgressEntity toEntity(LoyaltyProgress progress) {
        return LoyaltyProgressEntity.builder()
                .id(progress.getId())
                .customerId(progress.getCustomerId())
                .campaignId(progress.getCampaignId())
                .paidCount(progress.getPaidCount())
                .lastRewardAt(progress.getLastRewardAt())
                .updatedAt(progress.getUpdatedAt())
                .build();
    }

    private LoyaltyProgress toDomain(LoyaltyProgressEntity entity) {
        return new LoyaltyProgress(entity.getId(), entity.getCustomerId(), entity.getCampaignId(),
                entity.getPaidCount(), entity.getLastRewardAt(), entity.getUpdatedAt());
    }
}
