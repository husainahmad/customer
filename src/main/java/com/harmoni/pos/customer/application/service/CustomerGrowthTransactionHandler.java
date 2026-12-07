package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionEventHandler;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerGrowthTransactionHandler implements CustomerTransactionEventHandler {

    private final LoyaltyService loyaltyService;
    private final VisitRepository visits;
    private final CustomerMetricRepository metrics;
    private final CustomerSegmentRepository segments;
    private final EvaluateCampaignsUseCase campaigns;
    private final GenerateInsightsUseCase insightService;

    @Override
    @Transactional
    public void handle(CustomerTransaction transaction) {
        Long customerId = transaction.getCustomerId();
        if (customerId == null) {
            return;
        }
        loyaltyService.earnForOrder(transaction);
        recordVisit(transaction, customerId);
        updateMetrics(transaction, customerId);
    }

    private void recordVisit(CustomerTransaction transaction, long customerId) {
        String token = "order-" + transaction.getOrderId();
        if (visits.existsByVisitToken(token)) {
            return;
        }
        visits.insert(Visit.forOrder(customerId, transaction.getStoreId(),
                transaction.getOrderId(), transaction.getPaidAt()));
    }

    private void updateMetrics(CustomerTransaction transaction, long customerId) {
        CustomerMetric metric = metrics.findByCustomerId(customerId)
                .orElseGet(() -> CustomerMetric.forCustomer(customerId));
        metric.record(transaction.getTotalAmount(), transaction.getPaidAt(), favoriteCategory(transaction));
        CustomerMetric saved = metrics.save(metric);
        String segment = saved.segment().getCode();
        // Score is a bounded ranking signal, not the lifetime spend. Storing total
        // spend here overflowed DECIMAL(10,4) once a customer passed 999,999.
        segments.upsert(new CustomerSegment(null, customerId, segment, saved.getChurnScore()));
        campaigns.evaluateForTransaction(transaction, segment);
        insightService.generateForTransaction(transaction, saved, segment);
    }

    private static Integer favoriteCategory(CustomerTransaction transaction) {
        if (transaction.getItems() == null) {
            return null;
        }
        return transaction.getItems().stream()
                .map(TransactionItem::categoryId)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }
}
