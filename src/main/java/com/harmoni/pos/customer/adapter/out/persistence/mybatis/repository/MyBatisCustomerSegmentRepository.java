package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CustomerSegmentMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerSegmentEntity;
import com.harmoni.pos.customer.application.port.out.CustomerSegmentRepository;
import com.harmoni.pos.customer.domain.model.CustomerSegment;
import com.harmoni.pos.customer.domain.model.CustomerSegmentCode;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
public class MyBatisCustomerSegmentRepository implements CustomerSegmentRepository {

    private final CustomerSegmentMapper mapper;

    @Override
    public void upsert(CustomerSegment segment) {
        CustomerSegmentEntity entity = CustomerSegmentEntity.builder()
                .customerId(segment.customerId())
                .segmentCode(segment.segmentCode())
                .score(segment.score())
                .build();
        mapper.findSpendByCustomerId(segment.customerId())
                .ifPresentOrElse(existing -> {
                    entity.setId(existing.getId());
                    mapper.update(entity);
                }, () -> mapper.insert(entity));
    }

    @Override
    public void replaceRetentionSegment(long customerId, String retentionCode,
                                        java.math.BigDecimal score) {
        mapper.softDeleteByCustomerAndCodes(customerId, CustomerSegmentCode.RETENTION_CODES);
        if (retentionCode == null || retentionCode.isBlank()) {
            return;
        }
        mapper.insert(CustomerSegmentEntity.builder()
                .customerId(customerId)
                .segmentCode(retentionCode)
                .score(score)
                .build());
    }
}
