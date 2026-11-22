package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.InsightMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.InsightEntity;
import com.harmoni.pos.customer.application.port.out.InsightRepository;
import com.harmoni.pos.customer.domain.model.Insight;
import com.harmoni.pos.customer.domain.model.InsightType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MyBatisInsightRepository implements InsightRepository {

    private final InsightMapper mapper;

    @Override
    public Insight save(Insight insight) {
        InsightEntity entity = InsightEntity.builder()
                .customerId(insight.getCustomerId())
                .type(insight.getType().name())
                .title(insight.getTitle())
                .body(insight.getBody())
                .confidence(insight.getConfidence())
                .generatedAt(insight.getGeneratedAt())
                .build();
        mapper.insert(entity);
        return new Insight(entity.getId(), entity.getCustomerId(), insight.getType(),
                insight.getTitle(), insight.getBody(), insight.getConfidence(), insight.getGeneratedAt());
    }

    @Override
    public List<Insight> findByCustomerId(long customerId) {
        return mapper.findByCustomerId(customerId).stream()
                .map(entity -> new Insight(entity.getId(), entity.getCustomerId(),
                        InsightType.valueOf(entity.getType()), entity.getTitle(), entity.getBody(),
                        entity.getConfidence(), entity.getGeneratedAt()))
                .toList();
    }
}
