package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CustomerIdentity;

import java.util.Optional;

public interface CustomerIdentityRepository {

    Optional<CustomerIdentity> findByProviderAndExternalId(String provider, String externalId);

    CustomerIdentity save(CustomerIdentity identity);
}
