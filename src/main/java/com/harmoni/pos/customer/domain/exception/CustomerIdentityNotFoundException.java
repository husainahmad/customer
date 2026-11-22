package com.harmoni.pos.customer.domain.exception;

public class CustomerIdentityNotFoundException extends RuntimeException {

    public CustomerIdentityNotFoundException(String provider, String externalId) {
        super("Customer identity not found for " + provider + "/" + externalId);
    }
}
