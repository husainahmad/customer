package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.VisitMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.VisitEntity;
import com.harmoni.pos.customer.application.port.out.VisitRepository;
import com.harmoni.pos.customer.domain.model.Visit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MyBatisVisitRepository implements VisitRepository {

    private final VisitMapper mapper;

    @Override
    public void insert(Visit visit) {
        mapper.insert(VisitEntity.builder()
                .customerId(visit.getCustomerId())
                .storeId(visit.getStoreId())
                .visitToken(visit.getVisitToken())
                .startedAt(visit.getStartedAt())
                .endedAt(visit.getEndedAt())
                .build());
    }

    @Override
    public boolean existsByVisitToken(String visitToken) {
        return mapper.countByVisitToken(visitToken) > 0;
    }
}
