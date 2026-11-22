package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CustomerSegmentMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerSegmentEntity;
import com.harmoni.pos.customer.application.port.out.CustomerSegmentRepository;
import com.harmoni.pos.customer.domain.model.CustomerSegment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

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
        mapper.findByCustomerId(segment.customerId())
                .ifPresentOrElse(existing -> {
                    entity.setId(existing.getId());
                    mapper.update(entity);
                }, () -> mapper.insert(entity));
    }
}
