package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.out.AnalyticsRepository;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.application.port.out.InsightRepository;
import com.harmoni.pos.customer.domain.exception.CustomerMetricNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.Insight;
import com.harmoni.pos.customer.domain.model.InsightType;
import com.harmoni.pos.customer.domain.model.SalesSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsightServiceTest {

    @Mock
    private InsightRepository insights;

    @Mock
    private AnalyticsRepository analytics;

    @Mock
    private CustomerMetricRepository metrics;

    @InjectMocks
    private InsightService service;

    private static CustomerTransaction transaction() {
        return new CustomerTransaction(1L, 41, 7L, 2, new BigDecimal("2500"),
                Instant.parse("2026-11-21T04:00:00Z"), List.of(), Instant.now());
    }

    private static CustomerMetric metric(BigDecimal churnScore) {
        return new CustomerMetric(1L, 7L, new BigDecimal("2500"), 4,
                new BigDecimal("625.00"), null, 9, churnScore);
    }

    private void persistInsights() {
        when(insights.save(any(Insight.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void generateForTransaction_createsSalesAndSegmentInsights() {
        persistInsights();

        List<Insight> result = service.generateForTransaction(
                transaction(), metric(new BigDecimal("0.10")), "LOYAL");

        assertThat(result).extracting(Insight::getType)
                .containsExactly(InsightType.SALES, InsightType.CUSTOMER);
    }

    @Test
    void generateForTransaction_withHighChurn_addsRetentionInsight() {
        persistInsights();

        List<Insight> result = service.generateForTransaction(
                transaction(), metric(new BigDecimal("0.80")), "REGULAR");

        assertThat(result).extracting(Insight::getType)
                .containsExactly(InsightType.SALES, InsightType.RETENTION);
    }

    @Test
    void refresh_usesStoredMetrics() {
        when(metrics.findByCustomerId(7L)).thenReturn(Optional.of(metric(new BigDecimal("0.10"))));
        persistInsights();

        List<Insight> result = service.refresh(7L);

        assertThat(result).hasSize(2);
        assertThat(result).allSatisfy(insight -> assertThat(insight.getCustomerId()).isEqualTo(7L));
    }

    @Test
    void refresh_whenMetricsMissing_throws() {
        when(metrics.findByCustomerId(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refresh(7L))
                .isInstanceOf(CustomerMetricNotFoundException.class);
    }

    @Test
    void sales_delegatesToAnalyticsRepository() {
        Instant from = Instant.parse("2026-11-01T00:00:00Z");
        Instant to = Instant.parse("2026-11-30T00:00:00Z");
        SalesSummary summary = new SalesSummary(3, new BigDecimal("300"), new BigDecimal("100"), from, to);
        when(analytics.salesSummary(from, to)).thenReturn(summary);

        assertThat(service.sales(from, to)).isEqualTo(summary);
    }
}
