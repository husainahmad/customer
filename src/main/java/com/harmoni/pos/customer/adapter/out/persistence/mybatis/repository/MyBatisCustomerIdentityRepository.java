package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CustomerIdentityMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerIdentityEntity;
import com.harmoni.pos.customer.application.port.out.CustomerIdentityRepository;
import com.harmoni.pos.customer.domain.model.CustomerIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisCustomerIdentityRepository implements CustomerIdentityRepository {

    private final CustomerIdentityMapper mapper;

    @Override
    public Optional<CustomerIdentity> findByProviderAndExternalId(String provider, String externalId) {
        return mapper.findByProviderAndExternalId(provider, externalId)
                .map(entity -> new CustomerIdentity(entity.getId(), entity.getCustomerId(),
                        entity.getProvider(), entity.getExternalId()));
    }

    @Override
    public CustomerIdentity save(CustomerIdentity identity) {
        CustomerIdentityEntity entity = CustomerIdentityEntity.builder()
                .customerId(identity.customerId())
                .provider(identity.provider())
                .externalId(identity.externalId())
                .build();
        mapper.insert(entity);
        return new CustomerIdentity(entity.getId(), entity.getCustomerId(),
                entity.getProvider(), entity.getExternalId());
    }
}
