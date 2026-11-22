package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.LoyaltyAccount;

import java.util.Optional;

public interface GetLoyaltyAccountUseCase {

    Optional<LoyaltyAccount> findAccount(long customerId);

    LoyaltyAccount getAccount(long customerId);
}
