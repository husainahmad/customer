package com.harmoni.pos.customer.adapter.out.security;

import com.harmoni.pos.customer.domain.model.Customer;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerTokenIssuerTest {

    // Same value as auth/gateway harmoni.auth.encryption.salt.
    private static final String SECRET =
            "8ec37ce22d112cb941de84a3c79148cc4163de8fae365a2bb620ef029c9fe9e77f0a1e901f9b8c35037086a6674220c592a31b18a6d910a8db9ef17cffd45cbca4ee08a3ee6895ddf4dec7098cfbec75140ba5604491474fd96617e624be0cccbc7e005e06f0e7e846a0ae9333d7c5e0095d7e2202a14fbad01f044594c51e6b87ae2cf77c2a3bfc100ff98a1c4aa1958e9717a3f541c7c48301b62fdf339163ef0325319d876b806d528041b51d096b93534061b1b21809fa8c6cefda7b9ae9909e55d5efcb940dec2fde08c727502f4cb86d411a853629b7c4bea0b2ca36d53d06b1455fd7fd68ee59f65df6f2ebe88fe3f3af6c2514372ed97024534a7332";

    private CustomerTokenIssuer issuer;

    @BeforeEach
    void setUp() {
        issuer = new CustomerTokenIssuer();
        ReflectionTestUtils.setField(issuer, "secret", SECRET);
        ReflectionTestUtils.setField(issuer, "ttlMs", 3_600_000L);
    }

    @Test
    void issue_producesJwtWithCustomerIdPhoneAndCustomerRole() {
        Customer customer = new Customer(7L, 1, "Ahmad", "08123456789", "a@example.com", null, null);

        String token = issuer.issue(customer);

        // Verify with the gateway's exact parser/signing key so a secret mismatch
        // between customer and gateway fails this test instead of production.
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)))
                .build()
                .parseClaimsJws(token)
                .getBody();
        assertThat(claims.getSubject()).isEqualTo("08123456789");
        assertThat(claims.get("userId", Integer.class)).isEqualTo(7);
        assertThat((List<?>) claims.get("roles"))
                .first().extracting(role -> ((Map<?, ?>) role).get("name"))
                .isEqualTo("CUSTOMER");
        assertThat(claims.getExpiration()).isAfter(new java.util.Date());
    }
}
