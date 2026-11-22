package com.harmoni.pos.customer.domain.exception;

public class InvalidVoucherRedemptionException extends RuntimeException {

    public InvalidVoucherRedemptionException(String message) {
        super(message);
    }
}
