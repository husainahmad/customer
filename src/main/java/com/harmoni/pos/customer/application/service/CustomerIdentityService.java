package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.ResolveCustomerIdentityUseCase;
import com.harmoni.pos.customer.application.port.out.CustomerIdentityRepository;
import com.harmoni.pos.customer.domain.exception.CustomerIdentityNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerIdentityService implements ResolveCustomerIdentityUseCase {

    private final CustomerIdentityRepository identities;

    @Override
    public CustomerIdentity link(String provider, String externalId, long customerId) {
        return identities.save(new CustomerIdentity(null, customerId, provider, externalId));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerIdentity find(String provider, String externalId) {
        return identities.findByProviderAndExternalId(provider, externalId)
                .orElseThrow(() -> new CustomerIdentityNotFoundException(provider, externalId));
    }
}
