package com.harmoni.pos.customer.adapter.out.security;

import com.harmoni.pos.customer.domain.model.Customer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Mints customer-scoped JWTs using the same HMAC secret and algorithm as the
 * auth service, so the API gateway accepts them without any change.
 *
 * <p>Only used after the customer's phone has been validated against this
 * service. The token carries the customer id as {@code userId}, the phone as
 * subject, and a single {@code CUSTOMER} role.</p>
 */
@Component
public class CustomerTokenIssuer {

    private static final String CUSTOMER_ROLE = "CUSTOMER";

    @Value("${harmoni.auth.jwt.secret}")
    private String secret;

    @Value("${harmoni.auth.jwt.expired-time-ms:3600000}")
    private long ttlMs;

    public String issue(Customer customer) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(customer.getPhone())
                .setIssuedAt(Date.from(now))
                .claim("userId", customer.getId() == null ? 0 : customer.getId().intValue())
                .claim("roles", List.of(Map.of("name", CUSTOMER_ROLE)))
                .claim("permissions", List.of())
                .claim("scopes", List.of())
                .setExpiration(Date.from(now.plusMillis(ttlMs)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)), SignatureAlgorithm.HS256)
                .compact();
    }
}
