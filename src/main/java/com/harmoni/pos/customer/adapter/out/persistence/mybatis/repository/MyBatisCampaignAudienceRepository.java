package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CampaignAudienceMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CampaignAudienceEntity;
import com.harmoni.pos.customer.application.port.out.CampaignAudienceRepository;
import com.harmoni.pos.customer.domain.model.CampaignAudience;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisCampaignAudienceRepository implements CampaignAudienceRepository {

    private final CampaignAudienceMapper mapper;

    @Override
    public CampaignAudience save(CampaignAudience audience) {
        CampaignAudienceEntity entity = CampaignAudienceEntity.builder()
                .campaignId(audience.getCampaignId())
                .brandId(audience.getBrandId())
                .filterJson(audience.getFilterJson())
                .audienceSize(audience.getAudienceSize())
                .expectedRedemptions(audience.getExpectedRedemptions())
                .discountExposure(audience.getDiscountExposure())
                .status(audience.getStatus())
                .build();
        mapper.insert(entity);
        return reload(entity.getId());
    }

    @Override
    public Optional<CampaignAudience> findById(long id) {
        return mapper.findById(id).map(this::toDomain);
    }

    @Override
    public CampaignAudience approve(long id, String approvedBy) {
        mapper.approve(id, approvedBy);
        return reload(id);
    }

    @Override
    public CampaignAudience markIssued(long id) {
        mapper.markIssued(id);
        return reload(id);
    }

    private CampaignAudience reload(long id) {
        return mapper.findById(id)
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException("Campaign audience not found: " + id));
    }

    private CampaignAudience toDomain(CampaignAudienceEntity entity) {
        return new CampaignAudience(entity.getId(), entity.getCampaignId(), entity.getBrandId(),
                entity.getFilterJson(), entity.getAudienceSize(), entity.getExpectedRedemptions(),
                entity.getDiscountExposure(), entity.getStatus(), entity.getCreatedAt());
    }
}
