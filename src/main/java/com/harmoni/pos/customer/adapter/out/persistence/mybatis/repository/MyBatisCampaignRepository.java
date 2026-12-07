package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CampaignMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CampaignEntity;
import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignStatus;
import com.harmoni.pos.customer.domain.model.CampaignType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisCampaignRepository implements CampaignRepository {

    private final CampaignMapper mapper;

    @Override
    public Campaign save(Campaign campaign) {
        CampaignEntity entity = toEntity(campaign);
        if (entity.getId() == null) {
            mapper.insert(entity);
        } else {
            mapper.update(entity);
        }
        return mapper.findById(entity.getId())
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException("Campaign not found after save: " + campaign.getCode()));
    }

    @Override
    public Optional<Campaign> findById(long id) {
        return mapper.findById(id).map(this::toDomain);
    }

    @Override
    public List<Campaign> findRunningAt(Instant instant) {
        return mapper.findRunningAt(instant, CampaignStatus.ACTIVE.name()).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Campaign> findByBrand(Integer brandId, int limit) {
        return mapper.findByBrand(brandId, Math.max(1, Math.min(limit, 100))).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Campaign> findAll(int limit) {
        return mapper.findAll(Math.max(1, Math.min(limit, 100))).stream()
                .map(this::toDomain)
                .toList();
    }

    private static CampaignEntity toEntity(Campaign campaign) {
        return CampaignEntity.builder()
                .id(campaign.getId())
                .code(campaign.getCode())
                .name(campaign.getName())
                .type(campaign.getType().name())
                .status(campaign.getStatus().name())
                .brandId(campaign.getBrandId())
                .discountType(campaign.getDiscountType())
                .discountValue(campaign.getDiscountValue())
                .startAt(campaign.getStartAt())
                .endAt(campaign.getEndAt())
                .build();
    }

    private Campaign toDomain(CampaignEntity entity) {
        return new Campaign(entity.getId(), entity.getCode(), entity.getName(),
                CampaignType.valueOf(entity.getType()), CampaignStatus.valueOf(entity.getStatus()),
                entity.getBrandId(), entity.getDiscountType(), entity.getDiscountValue(),
                entity.getStartAt(), entity.getEndAt());
    }
}
