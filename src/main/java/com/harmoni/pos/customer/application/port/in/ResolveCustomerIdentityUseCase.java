package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerIdentity;

import java.util.Optional;

public interface ResolveCustomerIdentityUseCase {

    CustomerIdentity link(String provider, String externalId, long customerId);

    CustomerIdentity find(String provider, String externalId);
}
