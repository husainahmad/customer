package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.EvaluateCampaignsUseCase;
import com.harmoni.pos.customer.application.port.in.GenerateInsightsUseCase;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.application.port.out.CustomerSegmentRepository;
import com.harmoni.pos.customer.application.port.out.VisitRepository;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import com.harmoni.pos.customer.domain.model.CustomerSegment;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.TransactionItem;
import com.harmoni.pos.customer.domain.model.Visit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerGrowthTransactionHandlerTest {

    @Mock
    private LoyaltyService loyaltyService;

    @Mock
    private VisitRepository visits;

    @Mock
    private CustomerMetricRepository metrics;

    @Mock
    private CustomerSegmentRepository segments;

    @Mock
    private EvaluateCampaignsUseCase campaigns;

    @Mock
    private GenerateInsightsUseCase insightService;

    @InjectMocks
    private CustomerGrowthTransactionHandler handler;

    private static CustomerTransaction transaction() {
        return new CustomerTransaction(1L, 41, 7L, 2, new BigDecimal("2500"),
                Instant.parse("2026-11-21T04:00:00Z"),
                List.of(new TransactionItem(3, 9, new BigDecimal("2500"), BigDecimal.ZERO)),
                Instant.now());
    }

    @Test
    void handle_earnsPointsRecordsVisitUpdatesMetricsAndSegment() {
        when(visits.existsByVisitToken("order-41")).thenReturn(false);
        when(metrics.findByCustomerId(7L)).thenReturn(Optional.empty());
        when(metrics.save(any(CustomerMetric.class))).thenAnswer(invocation -> invocation.getArgument(0));

        handler.handle(transaction());

        verify(loyaltyService).earnForOrder(any(CustomerTransaction.class));
        verify(visits).insert(argThat(visit -> visit.getVisitToken().equals("order-41")
                && visit.getCustomerId() == 7L));
        ArgumentCaptor<CustomerMetric> metricCaptor = ArgumentCaptor.forClass(CustomerMetric.class);
        verify(metrics).save(metricCaptor.capture());
        assertThat(metricCaptor.getValue().getTotalSpend()).isEqualByComparingTo("2500");
        assertThat(metricCaptor.getValue().getVisitCount()).isEqualTo(1);
        assertThat(metricCaptor.getValue().getFavoriteCategoryId()).isEqualTo(9);
        verify(segments).upsert(argThat(segment -> segment.customerId() == 7L
                && segment.segmentCode().equals("LOYAL")));
        verify(campaigns).evaluateForTransaction(any(CustomerTransaction.class), eq("LOYAL"));
        verify(insightService).generateForTransaction(any(CustomerTransaction.class),
                any(CustomerMetric.class), eq("LOYAL"));
    }

    @Test
    void handle_whenVisitAlreadyRecorded_skipsVisit() {
        when(visits.existsByVisitToken("order-41")).thenReturn(true);
        when(metrics.findByCustomerId(7L)).thenReturn(Optional.empty());
        when(metrics.save(any(CustomerMetric.class))).thenAnswer(invocation -> invocation.getArgument(0));

        handler.handle(transaction());

        verify(visits, never()).insert(any(Visit.class));
    }

    @Test
    void handle_walkInTransaction_doesNothing() {
        handler.handle(new CustomerTransaction(1L, 41, null, 2, BigDecimal.TEN,
                Instant.now(), List.of(), Instant.now()));

        verifyNoInteractions(loyaltyService, visits, metrics, segments, campaigns, insightService);
    }
}
