package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.LoyaltyAccount;

import java.util.Optional;

public interface LoyaltyAccountRepository {

    Optional<LoyaltyAccount> findByCustomerId(long customerId);

    LoyaltyAccount save(LoyaltyAccount account);
}
