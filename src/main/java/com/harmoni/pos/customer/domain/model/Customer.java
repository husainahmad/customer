package com.harmoni.pos.customer.domain.model;

import lombok.Getter;

import java.time.Instant;

/**
 * Customer domain model.
 */
@Getter
public class Customer {

    private Long id;
    private Integer brandId;
    private String name;
    private String phone;
    private String email;
    private boolean whatsappOptIn;
    private Instant createdAt;
    private Instant updatedAt;

    public Customer(Long id, Integer brandId, String name, String phone, String email,
                    Instant createdAt, Instant updatedAt) {
        this(id, brandId, name, phone, email, false, createdAt, updatedAt);
    }

    public Customer(Long id, Integer brandId, String name, String phone, String email,
                    boolean whatsappOptIn, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.brandId = brandId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.whatsappOptIn = whatsappOptIn;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Customer create(String name, String phone, String email, Integer brandId) {
        return new Customer(null, brandId, name, phone, email, false, null, null);
    }

    public void updateProfile(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public void updateWhatsappConsent(boolean optIn) {
        this.whatsappOptIn = optIn;
    }

    public boolean hasId(Long otherId) {
        return id != null && id.equals(otherId);
    }
}
