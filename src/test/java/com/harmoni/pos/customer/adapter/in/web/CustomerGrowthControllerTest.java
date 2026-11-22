package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.application.port.in.GetCustomerMetricsUseCase;
import com.harmoni.pos.customer.application.port.in.ResolveCustomerIdentityUseCase;
import com.harmoni.pos.customer.domain.exception.CustomerIdentityNotFoundException;
import com.harmoni.pos.customer.domain.exception.CustomerMetricNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerIdentity;
import com.harmoni.pos.customer.domain.model.CustomerMetric;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerGrowthController.class)
class CustomerGrowthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetCustomerMetricsUseCase getCustomerMetricsUseCase;

    @MockitoBean
    private ResolveCustomerIdentityUseCase resolveCustomerIdentityUseCase;

    @Test
    void metrics_returnsAggregatesAndSegment() throws Exception {
        CustomerMetric metric = new CustomerMetric(1L, 7L, new BigDecimal("2500"), 4,
                new BigDecimal("625.00"), null, 9);
        when(getCustomerMetricsUseCase.getMetrics(7L)).thenReturn(metric);

        mockMvc.perform(get("/api/v1/growth/customers/7/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitCount").value(4))
                .andExpect(jsonPath("$.segment").value("LOYAL"));
    }

    @Test
    void metrics_whenMissing_returns404() throws Exception {
        when(getCustomerMetricsUseCase.getMetrics(7L))
                .thenThrow(new CustomerMetricNotFoundException(7L));

        mockMvc.perform(get("/api/v1/growth/customers/7/metrics"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_METRIC_NOT_FOUND"));
    }

    @Test
    void linkIdentity_returnsLinkedIdentity() throws Exception {
        when(resolveCustomerIdentityUseCase.link(any(), any(), anyLong()))
                .thenReturn(new CustomerIdentity(1L, 7L, "PHONE", "08123456789"));

        mockMvc.perform(post("/api/v1/growth/customers/identities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"PHONE\",\"externalId\":\"08123456789\",\"customerId\":7}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("PHONE"))
                .andExpect(jsonPath("$.customerId").value(7));
    }

    @Test
    void identity_whenMissing_returns404() throws Exception {
        when(resolveCustomerIdentityUseCase.find("PHONE", "unknown"))
                .thenThrow(new CustomerIdentityNotFoundException("PHONE", "unknown"));

        mockMvc.perform(get("/api/v1/growth/customers/identities/PHONE/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_IDENTITY_NOT_FOUND"));
    }
}
