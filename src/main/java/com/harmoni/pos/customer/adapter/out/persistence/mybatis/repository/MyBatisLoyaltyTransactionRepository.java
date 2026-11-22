package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.LoyaltyTransactionMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.LoyaltyTransactionEntity;
import com.harmoni.pos.customer.application.port.out.LoyaltyTransactionRepository;
import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyTransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MyBatisLoyaltyTransactionRepository implements LoyaltyTransactionRepository {

    private final LoyaltyTransactionMapper mapper;

    @Override
    public void insert(LoyaltyTransaction transaction) {
        mapper.insert(LoyaltyTransactionEntity.builder()
                .accountId(transaction.getAccountId())
                .type(transaction.getType().name())
                .points(transaction.getPoints())
                .orderId(transaction.getOrderId())
                .build());
    }

    @Override
    public List<LoyaltyTransaction> findByAccountIdOrderByCreatedAtDesc(long accountId) {
        return mapper.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(entity -> new LoyaltyTransaction(
                        entity.getId(), entity.getAccountId(),
                        LoyaltyTransactionType.valueOf(entity.getType()), entity.getPoints(),
                        entity.getOrderId(), entity.getCreatedAt()))
                .toList();
    }

    @Override
    public boolean existsByOrderIdAndType(int orderId, LoyaltyTransactionType type) {
        return mapper.countByOrderIdAndType(orderId, type.name()) > 0;
    }
}
