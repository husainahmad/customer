package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.InsightResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.SalesSummaryResponse;
import com.harmoni.pos.customer.application.port.in.GenerateInsightsUseCase;
import com.harmoni.pos.customer.application.port.in.GetInsightsUseCase;
import com.harmoni.pos.customer.application.port.in.GetSalesAnalyticsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Sales aggregates and customer insights")
public class AnalyticsController {

    private final GetSalesAnalyticsUseCase getSalesAnalyticsUseCase;
    private final GetInsightsUseCase getInsightsUseCase;
    private final GenerateInsightsUseCase generateInsightsUseCase;

    @Operation(summary = "Sales summary over an optional date range")
    @GetMapping("/sales")
    public SalesSummaryResponse sales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return SalesSummaryResponse.from(getSalesAnalyticsUseCase.sales(from, to));
    }

    @Operation(summary = "List insights for a customer")
    @GetMapping("/customers/{customerId}/insights")
    public List<InsightResponse> insights(@PathVariable long customerId) {
        return getInsightsUseCase.byCustomer(customerId).stream()
                .map(InsightResponse::from)
                .toList();
    }

    @Operation(summary = "Regenerate insights for a customer")
    @PostMapping("/customers/{customerId}/insights/refresh")
    public List<InsightResponse> refresh(@PathVariable long customerId) {
        return generateInsightsUseCase.refresh(customerId).stream()
                .map(InsightResponse::from)
                .toList();
    }
}
