package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.application.port.in.GenerateInsightsUseCase;
import com.harmoni.pos.customer.application.port.in.GetInsightsUseCase;
import com.harmoni.pos.customer.application.port.in.GetSalesAnalyticsUseCase;
import com.harmoni.pos.customer.domain.model.Insight;
import com.harmoni.pos.customer.domain.model.InsightType;
import com.harmoni.pos.customer.domain.model.SalesSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalyticsController.class)
class AnalyticsControllerTest {

    private static final Instant NOW = Instant.parse("2026-11-21T04:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetSalesAnalyticsUseCase getSalesAnalyticsUseCase;

    @MockitoBean
    private GetInsightsUseCase getInsightsUseCase;

    @MockitoBean
    private GenerateInsightsUseCase generateInsightsUseCase;

    private static Insight insight() {
        return new Insight(1L, 7L, InsightType.SALES, "Sales momentum", "Lifetime spend 2500",
                new BigDecimal("0.95"), NOW);
    }

    @Test
    void sales_returnsSummary() throws Exception {
        when(getSalesAnalyticsUseCase.sales(any(), any()))
                .thenReturn(new SalesSummary(3, new BigDecimal("300"), new BigDecimal("100"), null, null));

        mockMvc.perform(get("/api/v1/analytics/sales")
                        .param("from", "2026-11-01T00:00:00Z")
                        .param("to", "2026-11-30T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCount").value(3))
                .andExpect(jsonPath("$.totalRevenue").value(300));
    }

    @Test
    void insights_returnsCustomerInsights() throws Exception {
        when(getInsightsUseCase.byCustomer(7L)).thenReturn(List.of(insight()));

        mockMvc.perform(get("/api/v1/analytics/customers/7/insights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("SALES"))
                .andExpect(jsonPath("$[0].title").value("Sales momentum"));
    }

    @Test
    void refresh_regeneratesInsights() throws Exception {
        when(generateInsightsUseCase.refresh(7L)).thenReturn(List.of(insight()));

        mockMvc.perform(post("/api/v1/analytics/customers/7/insights/refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerId").value(7));
    }
}
