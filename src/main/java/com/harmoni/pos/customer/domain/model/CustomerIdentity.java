package com.harmoni.pos.customer.domain.model;

public record CustomerIdentity(Long id, Long customerId, String provider, String externalId) {
}
