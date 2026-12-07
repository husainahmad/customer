package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.LoyaltyProgress;

import java.util.List;
import java.util.Optional;

public interface LoyaltyProgressRepository {

    Optional<LoyaltyProgress> find(long customerId, long campaignId);

    List<LoyaltyProgress> findByCustomerId(long customerId);

    LoyaltyProgress save(LoyaltyProgress progress);
}
