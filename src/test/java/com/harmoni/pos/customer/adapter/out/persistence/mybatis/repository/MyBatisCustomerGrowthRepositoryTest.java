package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CustomerSegmentMapper;
import com.harmoni.pos.customer.application.port.out.CustomerIdentityRepository;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.application.port.out.CustomerSegmentRepository;
import com.harmoni.pos.customer.application.port.out.LoyaltyAccountRepository;
import com.harmoni.pos.customer.application.port.out.LoyaltyTransactionRepository;
import com.harmoni.pos.customer.application.port.out.VisitRepository;
import com.harmoni.pos.customer.domain.model.CustomerIdentity;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import com.harmoni.pos.customer.domain.model.CustomerSegment;
import com.harmoni.pos.customer.domain.model.LoyaltyAccount;
import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyTransactionType;
import com.harmoni.pos.customer.domain.model.LoyaltyTier;
import com.harmoni.pos.customer.domain.model.Visit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisTest
@Import({MyBatisLoyaltyAccountRepository.class, MyBatisLoyaltyTransactionRepository.class,
        MyBatisVisitRepository.class, MyBatisCustomerMetricRepository.class,
        MyBatisCustomerSegmentRepository.class, MyBatisCustomerIdentityRepository.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:customer_growth_repo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyBatisCustomerGrowthRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private LoyaltyAccountRepository accounts;

    @Autowired
    private LoyaltyTransactionRepository transactions;

    @Autowired
    private VisitRepository visits;

    @Autowired
    private CustomerMetricRepository metrics;

    @Autowired
    private CustomerSegmentRepository segments;

    @Autowired
    private CustomerSegmentMapper segmentMapper;

    @Autowired
    private CustomerIdentityRepository identities;

    @BeforeAll
    void initSchema() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(
                    new ClassPathResource("sql/schema-test.sql"), StandardCharsets.UTF_8));
        }
    }

    @Test
    void loyaltyAccount_roundTripsAndUpdatesTier() {
        LoyaltyAccount created = accounts.save(LoyaltyAccount.forCustomer(7L));
        assertThat(created.getId()).isNotNull();

        LoyaltyAccount updated = accounts.save(
                new LoyaltyAccount(created.getId(), 7L, 120, 620));

        assertThat(updated.getPointsBalance()).isEqualTo(120);
        assertThat(updated.tier()).isEqualTo(LoyaltyTier.SILVER);
    }

    @Test
    void loyaltyTransactions_areTrackedPerOrderAndType() {
        LoyaltyAccount account = accounts.save(LoyaltyAccount.forCustomer(8L));

        transactions.insert(LoyaltyTransaction.earn(account.getId(), 5, 77));

        assertThat(transactions.existsByOrderIdAndType(77, LoyaltyTransactionType.EARN)).isTrue();
        assertThat(transactions.existsByOrderIdAndType(77, LoyaltyTransactionType.REDEEM)).isFalse();
        assertThat(transactions.findByAccountIdOrderByCreatedAtDesc(account.getId())).hasSize(1);
    }

    @Test
    void visits_areDeduplicatedByToken() {
        Visit visit = Visit.forOrder(7L, 2, 99, Instant.now());
        visits.insert(visit);

        assertThat(visits.existsByVisitToken("order-99")).isTrue();
        assertThat(visits.existsByVisitToken("order-100")).isFalse();
    }

    @Test
    void customerMetrics_roundTrip() {
        CustomerMetric metric = CustomerMetric.forCustomer(7L);
        metric.record(new BigDecimal("2500"), Instant.now(), 9);

        CustomerMetric saved = metrics.save(metric);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTotalSpend()).isEqualByComparingTo("2500");
        assertThat(saved.getVisitCount()).isEqualTo(1);
        assertThat(metrics.findByCustomerId(7L)).isPresent();
    }

    @Test
    void segments_upsertReplacesExistingAssignment() {
        segments.upsert(new CustomerSegment(null, 7L, "NEW", BigDecimal.ZERO));
        segments.upsert(new CustomerSegment(null, 7L, "LOYAL", new BigDecimal("2500")));

        assertThat(segmentMapper.findByCustomerId(7L).orElseThrow().getSegmentCode()).isEqualTo("LOYAL");
    }

    @Test
    void identities_canBeLinkedAndResolved() {
        CustomerIdentity saved = identities.save(new CustomerIdentity(null, 7L, "PHONE", "08123456789"));

        assertThat(saved.id()).isNotNull();
        assertThat(identities.findByProviderAndExternalId("PHONE", "08123456789")).isPresent();
        assertThat(identities.findByProviderAndExternalId("PHONE", "unknown")).isEmpty();
    }
}
