package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyTransactionType;

import java.util.List;

public interface LoyaltyTransactionRepository {

    void insert(LoyaltyTransaction transaction);

    List<LoyaltyTransaction> findByAccountIdOrderByCreatedAtDesc(long accountId);

    boolean existsByOrderIdAndType(int orderId, LoyaltyTransactionType type);
}
