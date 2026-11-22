package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.CustomerIdentity;

public record CustomerIdentityResponse(Long id, Long customerId, String provider, String externalId) {

    public static CustomerIdentityResponse from(CustomerIdentity identity) {
        return new CustomerIdentityResponse(identity.id(), identity.customerId(),
                identity.provider(), identity.externalId());
    }
}
