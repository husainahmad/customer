package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.GenerateInsightsUseCase;
import com.harmoni.pos.customer.application.port.in.GetInsightsUseCase;
import com.harmoni.pos.customer.application.port.in.GetSalesAnalyticsUseCase;
import com.harmoni.pos.customer.application.port.in.RecordAiInsightCommand;
import com.harmoni.pos.customer.application.port.in.RecordAiInsightUseCase;
import com.harmoni.pos.customer.application.port.out.AnalyticsRepository;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.application.port.out.InsightRepository;
import com.harmoni.pos.customer.domain.exception.CustomerMetricNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.Insight;
import com.harmoni.pos.customer.domain.model.InsightType;
import com.harmoni.pos.customer.domain.model.SalesSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InsightService implements GenerateInsightsUseCase, GetInsightsUseCase, GetSalesAnalyticsUseCase,
        RecordAiInsightUseCase {

    private static final BigDecimal HIGH_CONFIDENCE = new BigDecimal("0.95");
    private static final BigDecimal RETENTION_THRESHOLD = new BigDecimal("0.50");

    private final InsightRepository insights;
    private final AnalyticsRepository analytics;
    private final CustomerMetricRepository metrics;

    @Override
    public List<Insight> generateForTransaction(CustomerTransaction transaction, CustomerMetric metric,
                                                String segment) {
        Instant at = transaction.getPaidAt() == null ? Instant.now() : transaction.getPaidAt();
        return buildInsights(metric, segment, at).stream().map(insights::save).toList();
    }

    @Override
    public List<Insight> refresh(long customerId) {
        CustomerMetric metric = metrics.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerMetricNotFoundException(customerId));
        return buildInsights(metric, metric.segment().getCode(), Instant.now()).stream()
                .map(insights::save)
                .toList();
    }

    @Override
    public Insight record(RecordAiInsightCommand command) {
        Instant at = command.generatedAt() == null ? Instant.now() : command.generatedAt();
        return insights.save(Insight.of(command.customerId(), command.type(), command.title(),
                command.body(), command.confidence(), at));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Insight> byCustomer(long customerId) {
        return insights.findByCustomerId(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public SalesSummary sales(Instant from, Instant to) {
        return analytics.salesSummary(from, to);
    }

    private List<Insight> buildInsights(CustomerMetric metric, String segment, Instant at) {
        List<Insight> result = new ArrayList<>();
        result.add(Insight.of(metric.getCustomerId(), InsightType.SALES, "Sales momentum",
                "Lifetime spend " + metric.getTotalSpend() + " across " + metric.getVisitCount() + " visits.",
                HIGH_CONFIDENCE, at));

        if ("VIP".equalsIgnoreCase(segment) || "LOYAL".equalsIgnoreCase(segment)) {
            result.add(Insight.of(metric.getCustomerId(), InsightType.CUSTOMER, "High-value customer",
                    "Customer belongs to segment " + segment + " with average order value "
                            + metric.getAvgOrderValue() + ".",
                    HIGH_CONFIDENCE, at));
        }

        if (metric.getChurnScore() != null
                && metric.getChurnScore().compareTo(RETENTION_THRESHOLD) > 0) {
            result.add(Insight.of(metric.getCustomerId(), InsightType.RETENTION, "Retention risk",
                    "Churn score is " + metric.getChurnScore() + "; consider a win-back campaign.",
                    new BigDecimal("0.80"), at));
        }
        return result;
    }
}
