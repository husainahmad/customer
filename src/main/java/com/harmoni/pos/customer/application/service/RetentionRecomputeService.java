package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.RecomputeRetentionUseCase;
import com.harmoni.pos.customer.application.port.out.CustomerMetricRepository;
import com.harmoni.pos.customer.application.port.out.CustomerSegmentRepository;
import com.harmoni.pos.customer.config.RetentionProperties;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import com.harmoni.pos.customer.domain.model.CustomerSegmentCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetentionRecomputeService implements RecomputeRetentionUseCase {

    private static final int PAGE_SIZE = 500;

    private final CustomerMetricRepository metrics;
    private final CustomerSegmentRepository segments;
    private final RetentionProperties properties;

    @Scheduled(cron = "${harmoni.retention.recompute-cron:0 0 2 * * *}")
    public void scheduledRecompute() {
        if (!properties.isRecomputeEnabled()) {
            return;
        }
        int updated = recomputeAll();
        log.info("Retention recompute finished: {} customer metrics updated", updated);
    }

    @Override
    @Transactional
    public int recomputeAll() {
        int offset = 0;
        int updated = 0;
        while (true) {
            List<CustomerMetric> page = metrics.findAll(offset, PAGE_SIZE);
            if (page.isEmpty()) {
                break;
            }
            for (CustomerMetric metric : page) {
                metric.recomputeChurn(properties.getLapsedDays());
                metrics.save(metric);
                long days = metric.daysSinceLastVisit();
                int visitCount = metric.getVisitCount();
                CustomerSegmentCode retention = days == Long.MAX_VALUE
                        ? CustomerSegmentCode.LAPSED
                        : CustomerSegmentCode.forRetention(visitCount, days,
                                properties.getAtRiskDays(), properties.getLapsedDays());
                segments.replaceRetentionSegment(metric.getCustomerId(), retention.getCode(),
                        metric.getChurnScore());
                updated++;
            }
            if (page.size() < PAGE_SIZE) {
                break;
            }
            offset += PAGE_SIZE;
        }
        return updated;
    }
}
