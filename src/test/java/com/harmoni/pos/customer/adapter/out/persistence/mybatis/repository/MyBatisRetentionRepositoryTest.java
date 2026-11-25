package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.application.port.out.RetentionRepository;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import com.harmoni.pos.customer.domain.model.RetentionOverview;
import com.harmoni.pos.customer.domain.model.RetentionSegmentSummary;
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
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisTest
@Import(MyBatisRetentionRepository.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:customer_retention_repo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyBatisRetentionRepositoryTest {

    private static final Instant NOW = Instant.now();

    @Autowired
    private DataSource dataSource;

    @Autowired
    private RetentionRepository retention;

    @BeforeAll
    void initSchema() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(
                    new ClassPathResource("sql/schema-test.sql"), StandardCharsets.UTF_8));
        }
    }

    @Test
    void retentionAggregatesAndAudienceQueriesWork() throws Exception {
        seed();

        Instant from = NOW.minus(30, ChronoUnit.DAYS);
        RetentionOverview overview = retention.overview(1, null, from, NOW, 30, 60);

        assertThat(overview.totalCustomers()).isEqualTo(2);
        assertThat(overview.atRiskCustomers()).isEqualTo(1);
        assertThat(overview.lapsedCustomers()).isEqualTo(1);
        assertThat(overview.revenueAtRisk()).isEqualByComparingTo("150000");

        List<RetentionSegmentSummary> segments = retention.segmentDistribution(1, null);
        assertThat(segments).extracting(RetentionSegmentSummary::segmentCode)
                .containsExactlyInAnyOrder("AT_RISK", "LAPSED");

        RetentionFilter filter = RetentionFilter.of(1, null, "AT_RISK", 30, null, 0, 30);
        List<RetentionCustomer> customers = retention.retentionCustomers(filter, true);
        assertThat(customers).hasSize(1);
        assertThat(customers.get(0).customerId()).isEqualTo(1L);
        assertThat(retention.countRetentionCustomers(filter, true)).isEqualTo(1);

        assertThat(retention.redemptionRate(1, NOW.minus(90, ChronoUnit.DAYS)))
                .isEqualByComparingTo("1.0000");

        assertThat(retention.cohorts(1, NOW.minus(120, ChronoUnit.DAYS), NOW)).isNotEmpty();
    }

    private void seed() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            insertCustomer(connection, 1, 1, true);
            insertCustomer(connection, 2, 1, true);
            insertCustomer(connection, 3, 2, true);

            insertMetric(connection, 1, 1, "100000", 3, NOW.minus(40, ChronoUnit.DAYS));
            insertMetric(connection, 2, 2, "50000", 1, NOW.minus(90, ChronoUnit.DAYS));
            insertMetric(connection, 3, 3, "70000", 2, NOW.minus(10, ChronoUnit.DAYS));

            insertSegment(connection, 1, "AT_RISK");
            insertSegment(connection, 2, "LAPSED");
            insertSegment(connection, 3, "FREQUENT");

            insertVisit(connection, 1, 1, "v-1a", NOW.minus(40, ChronoUnit.DAYS));
            insertVisit(connection, 1, 1, "v-1b", NOW.minus(5, ChronoUnit.DAYS));
            insertVisit(connection, 2, 1, "v-2a", NOW.minus(90, ChronoUnit.DAYS));
            insertVisit(connection, 3, 1, "v-3a", NOW.minus(10, ChronoUnit.DAYS));

            insertCampaign(connection, 1, 1);
            insertVoucher(connection, 1, 1, 1, "REDEEMED", NOW.minus(5, ChronoUnit.DAYS));
            insertRedemption(connection, 1, 100);
            insertTransaction(connection, 100, 1, "20000", NOW.minus(5, ChronoUnit.DAYS));
        }
    }

    private void insertCustomer(Connection c, long id, int brandId, boolean optIn) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO customers (id, brand_id, name, whatsapp_opt_in) VALUES (?,?,?,?)")) {
            ps.setLong(1, id);
            ps.setInt(2, brandId);
            ps.setString(3, "Customer " + id);
            ps.setBoolean(4, optIn);
            ps.executeUpdate();
        }
    }

    private void insertMetric(Connection c, long id, long customerId, String spend, int visits,
                              Instant lastVisit) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO customer_metrics (id, customer_id, total_spend, visit_count, "
                        + "avg_order_value, last_visit_at, churn_score) VALUES (?,?,?,?,?,?,?)")) {
            ps.setLong(1, id);
            ps.setLong(2, customerId);
            ps.setBigDecimal(3, new BigDecimal(spend));
            ps.setInt(4, visits);
            ps.setBigDecimal(5, new BigDecimal(spend)
                    .divide(BigDecimal.valueOf(Math.max(visits, 1)), 2, java.math.RoundingMode.HALF_UP));
            ps.setTimestamp(6, Timestamp.from(lastVisit));
            ps.setBigDecimal(7, BigDecimal.ZERO);
            ps.executeUpdate();
        }
    }

    private void insertSegment(Connection c, long customerId, String code) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO customer_segments (customer_id, segment_code, score) VALUES (?,?,?)")) {
            ps.setLong(1, customerId);
            ps.setString(2, code);
            ps.setBigDecimal(3, BigDecimal.ZERO);
            ps.executeUpdate();
        }
    }

    private void insertVisit(Connection c, long customerId, int storeId, String token,
                             Instant startedAt) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO visits (customer_id, store_id, visit_token, started_at) VALUES (?,?,?,?)")) {
            ps.setLong(1, customerId);
            ps.setInt(2, storeId);
            ps.setString(3, token);
            ps.setTimestamp(4, Timestamp.from(startedAt));
            ps.executeUpdate();
        }
    }

    private void insertCampaign(Connection c, long id, int brandId) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO campaigns (id, code, name, type, status, brand_id, discount_value) "
                        + "VALUES (?,?,?,?,?,?,?)")) {
            ps.setLong(1, id);
            ps.setString(2, "RET-1");
            ps.setString(3, "Retention");
            ps.setString(4, "VOUCHER");
            ps.setString(5, "ACTIVE");
            ps.setInt(6, brandId);
            ps.setBigDecimal(7, new BigDecimal("10000"));
            ps.executeUpdate();
        }
    }

    private void insertVoucher(Connection c, long id, long campaignId, long customerId,
                               String status, Instant createdAt) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO vouchers (id, code, campaign_id, customer_id, status, created_at) "
                        + "VALUES (?,?,?,?,?,?)")) {
            ps.setLong(1, id);
            ps.setString(2, "RET-1-" + id);
            ps.setLong(3, campaignId);
            ps.setLong(4, customerId);
            ps.setString(5, status);
            ps.setTimestamp(6, Timestamp.from(createdAt));
            ps.executeUpdate();
        }
    }

    private void insertRedemption(Connection c, long voucherId, int orderId) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO voucher_redemptions (voucher_id, order_id) VALUES (?,?)")) {
            ps.setLong(1, voucherId);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private void insertTransaction(Connection c, int orderId, long customerId, String amount,
                                   Instant paidAt) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO customer_transactions (order_id, customer_id, total_amount, paid_at) "
                        + "VALUES (?,?,?,?)")) {
            ps.setInt(1, orderId);
            ps.setLong(2, customerId);
            ps.setBigDecimal(3, new BigDecimal(amount));
            ps.setTimestamp(4, Timestamp.from(paidAt));
            ps.executeUpdate();
        }
    }
}
