package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;

import java.util.List;

public interface GetLoyaltyHistoryUseCase {

    List<LoyaltyTransaction> history(long customerId);
}
