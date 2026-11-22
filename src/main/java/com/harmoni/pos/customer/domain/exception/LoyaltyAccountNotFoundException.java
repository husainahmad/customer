package com.harmoni.pos.customer.domain.exception;

public class LoyaltyAccountNotFoundException extends RuntimeException {

    public LoyaltyAccountNotFoundException(long customerId) {
        super("Loyalty account not found for customer " + customerId);
    }
}
