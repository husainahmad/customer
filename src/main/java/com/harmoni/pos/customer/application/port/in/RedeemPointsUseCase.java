package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.LoyaltyAccount;

public interface RedeemPointsUseCase {

    LoyaltyAccount redeem(long customerId, int points);
}
