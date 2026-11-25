package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.application.port.out.CustomerSegmentRepository;
import com.harmoni.pos.customer.config.RetentionProperties;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetentionRecomputeServiceTest {

    @Test
    void recomputeMarksIdleCustomersAtRiskAndUpdatesChurn() {
        CustomerMetricRepository metrics = mock(CustomerMetricRepository.class);
        CustomerSegmentRepository segments = mock(CustomerSegmentRepository.class);
        RetentionProperties properties = new RetentionProperties();
        properties.setAtRiskDays(30);
        properties.setLapsedDays(60);

        CustomerMetric metric = new CustomerMetric(1L, 7L, new BigDecimal("100000"),
                3, new BigDecimal("33333"), Instant.now().minus(40, ChronoUnit.DAYS),
                null, BigDecimal.ZERO);
        when(metrics.findAll(0, 500)).thenReturn(List.of(metric));

        RetentionRecomputeService service =
                new RetentionRecomputeService(metrics, segments, properties);

        int updated = service.recomputeAll();

        assertThat(updated).isEqualTo(1);
        assertThat(metric.getChurnScore()).isGreaterThan(BigDecimal.ZERO);
        verify(metrics).save(any(CustomerMetric.class));
        verify(segments).replaceRetentionSegment(eq(7L), eq("AT_RISK"), any(BigDecimal.class));
    }

    @Test
    void recomputeMarksMissingLastVisitAsLapsed() {
        CustomerMetricRepository metrics = mock(CustomerMetricRepository.class);
        CustomerSegmentRepository segments = mock(CustomerSegmentRepository.class);
        RetentionProperties properties = new RetentionProperties();

        CustomerMetric metric = new CustomerMetric(2L, 9L, BigDecimal.ZERO, 0, BigDecimal.ZERO,
                null, null, BigDecimal.ZERO);
        when(metrics.findAll(0, 500)).thenReturn(List.of(metric));

        new RetentionRecomputeService(metrics, segments, properties).recomputeAll();

        verify(segments).replaceRetentionSegment(eq(9L), eq("LAPSED"), any(BigDecimal.class));
    }
}
