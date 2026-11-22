package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.harmoni.pos.customer.application.port.out.AnalyticsRepository;
import com.harmoni.pos.customer.application.port.out.InsightRepository;
import com.harmoni.pos.customer.domain.model.Insight;
import com.harmoni.pos.customer.domain.model.InsightType;
import com.harmoni.pos.customer.domain.model.SalesSummary;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisTest
@Import({MyBatisInsightRepository.class, MyBatisAnalyticsRepository.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:analytics_repo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyBatisAnalyticsRepositoryTest {

    private static final Instant NOW = Instant.parse("2026-11-21T04:00:00Z");

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private InsightRepository insights;

    @Autowired
    private AnalyticsRepository analytics;

    @BeforeAll
    void initSchema() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(
                    new ClassPathResource("sql/schema-test.sql"), StandardCharsets.UTF_8));
        }
    }

    @Test
    void insight_roundTripsByCustomer() {
        Insight saved = insights.save(Insight.of(7L, InsightType.SALES, "Sales momentum",
                "Lifetime spend 2500", new BigDecimal("0.95"), NOW));

        assertThat(saved.getId()).isNotNull();
        assertThat(insights.findByCustomerId(7L)).hasSize(1);
        assertThat(insights.findByCustomerId(7L).get(0).getType()).isEqualTo(InsightType.SALES);
        assertThat(insights.findByCustomerId(8L)).isEmpty();
    }

    @Test
    void salesSummary_aggregatesTransactionsWithinRange() {
        jdbcTemplate.update("INSERT INTO customer_transactions (order_id, total_amount, paid_at) VALUES (?, ?, ?)",
                201, new BigDecimal("100.00"), java.sql.Timestamp.from(NOW));
        jdbcTemplate.update("INSERT INTO customer_transactions (order_id, total_amount, paid_at) VALUES (?, ?, ?)",
                202, new BigDecimal("200.00"), java.sql.Timestamp.from(NOW));

        SalesSummary summary = analytics.salesSummary(
                Instant.parse("2026-11-01T00:00:00Z"), Instant.parse("2026-11-30T00:00:00Z"));

        assertThat(summary.orderCount()).isEqualTo(2);
        assertThat(summary.totalRevenue()).isEqualByComparingTo("300.00");
        assertThat(summary.avgOrderValue()).isEqualByComparingTo("150.00");
    }
}
