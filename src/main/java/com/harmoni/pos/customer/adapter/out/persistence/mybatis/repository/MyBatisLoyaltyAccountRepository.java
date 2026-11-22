package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.LoyaltyAccountMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.LoyaltyAccountEntity;
import com.harmoni.pos.customer.application.port.out.LoyaltyAccountRepository;
import com.harmoni.pos.customer.domain.model.LoyaltyAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisLoyaltyAccountRepository implements LoyaltyAccountRepository {

    private final LoyaltyAccountMapper mapper;

    @Override
    public Optional<LoyaltyAccount> findByCustomerId(long customerId) {
        return mapper.findByCustomerId(customerId).map(this::toDomain);
    }

    @Override
    public LoyaltyAccount save(LoyaltyAccount account) {
        LoyaltyAccountEntity entity = toEntity(account);
        if (entity.getId() == null) {
            mapper.insert(entity);
        } else {
            mapper.update(entity);
        }
        return mapper.findByCustomerId(account.getCustomerId())
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException(
                        "Loyalty account not found after save: customer " + account.getCustomerId()));
    }

    private static LoyaltyAccountEntity toEntity(LoyaltyAccount account) {
        return LoyaltyAccountEntity.builder()
                .id(account.getId())
                .customerId(account.getCustomerId())
                .pointsBalance(account.getPointsBalance())
                .lifetimePoints(account.getLifetimePoints())
                .tier(account.tier().name())
                .build();
    }

    private LoyaltyAccount toDomain(LoyaltyAccountEntity entity) {
        return new LoyaltyAccount(entity.getId(), entity.getCustomerId(),
                entity.getPointsBalance(), entity.getLifetimePoints());
    }
}
