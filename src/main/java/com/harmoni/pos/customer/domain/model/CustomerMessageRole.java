package com.harmoni.pos.customer.domain.model;

import com.harmoni.pos.customer.domain.exception.InvalidCustomerMessageException;
import lombok.Getter;

/**
 * Role of a chat message within a customer session.
 */
@Getter
public enum CustomerMessageRole {

    USER,
    ASSISTANT;

    public static CustomerMessageRole from(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidCustomerMessageException("Unknown message role: " + raw);
        }
    }
}
