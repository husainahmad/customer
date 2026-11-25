package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.PageResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RetentionCohortResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RetentionCustomerResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RetentionOverviewResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RetentionSegmentResponse;
import com.harmoni.pos.customer.application.port.in.GetRetentionCohortsUseCase;
import com.harmoni.pos.customer.application.port.in.GetRetentionOverviewUseCase;
import com.harmoni.pos.customer.application.port.in.GetRetentionSegmentsUseCase;
import com.harmoni.pos.customer.application.port.in.ListRetentionCustomersUseCase;
import com.harmoni.pos.customer.application.port.in.PageResult;
import com.harmoni.pos.customer.application.port.in.RecomputeRetentionUseCase;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/growth/retention")
@RequiredArgsConstructor
@Tag(name = "Retention", description = "Franchise-scoped customer retention overview and audiences")
public class RetentionController {

    private final GetRetentionOverviewUseCase overviewUseCase;
    private final GetRetentionSegmentsUseCase segmentsUseCase;
    private final GetRetentionCohortsUseCase cohortsUseCase;
    private final ListRetentionCustomersUseCase customersUseCase;
    private final RecomputeRetentionUseCase recomputeUseCase;

    @Operation(summary = "Retention KPIs for a brand (optionally one store)")
    @GetMapping("/overview")
    public RetentionOverviewResponse overview(
            @RequestParam Integer brandId,
            @RequestParam(required = false) Integer storeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return RetentionOverviewResponse.from(overviewUseCase.overview(brandId, storeId, from, to));
    }

    @Operation(summary = "Retention segment distribution")
    @GetMapping("/segments")
    public List<RetentionSegmentResponse> segments(@RequestParam Integer brandId,
                                                   @RequestParam(required = false) Integer storeId) {
        return segmentsUseCase.segments(brandId, storeId).stream()
                .map(RetentionSegmentResponse::from)
                .toList();
    }

    @Operation(summary = "Monthly cohorts with 30-day repeat retention")
    @GetMapping("/cohorts")
    public List<RetentionCohortResponse> cohorts(
            @RequestParam Integer brandId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return cohortsUseCase.cohorts(brandId, from, to).stream()
                .map(RetentionCohortResponse::from)
                .toList();
    }

    @Operation(summary = "List at-risk or lapsed customers (no personal data)")
    @GetMapping("/customers")
    public PageResponse<RetentionCustomerResponse> customers(
            @RequestParam Integer brandId,
            @RequestParam(required = false) Integer storeId,
            @RequestParam(required = false) String segment,
            @RequestParam(required = false) Integer inactiveDays,
            @RequestParam(required = false) BigDecimal minSpend,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(defaultValue = "false") boolean optInOnly) {
        RetentionFilter filter = RetentionFilter.of(brandId, storeId, segment, inactiveDays,
                minSpend, page, size);
        PageResult<RetentionCustomer> result = customersUseCase.customers(filter, optInOnly);
        return PageResponse.of(result, RetentionCustomerResponse::from);
    }

    @Operation(summary = "Recompute churn and retention segments")
    @PostMapping("/recompute")
    public Map<String, Integer> recompute() {
        return Map.of("updated", recomputeUseCase.recomputeAll());
    }
}
