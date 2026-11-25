package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.PageResult;
import com.harmoni.pos.customer.application.port.out.RetentionRepository;
import com.harmoni.pos.customer.config.RetentionProperties;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import com.harmoni.pos.customer.domain.model.RetentionOverview;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RetentionQueryServiceTest {

    private final RetentionRepository retention = mock(RetentionRepository.class);
    private final RetentionQueryService service =
            new RetentionQueryService(retention, new RetentionProperties());

    @Test
    void overviewRequiresBrand() {
        assertThatThrownBy(() -> service.overview(null, null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("brandId");
    }

    @Test
    void overviewRejectsReversedRange() {
        Instant now = Instant.now();
        assertThatThrownBy(() -> service.overview(1, null, now, now.minusSeconds(60)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("from");
    }

    @Test
    void overviewDefaultsDateWindow() {
        RetentionOverview overview = new RetentionOverview(1, null, Instant.EPOCH, Instant.EPOCH,
                10, 2, 3, 4, 1, 0.5, 2.1, BigDecimal.TEN, 0.3);
        when(retention.overview(eq(1), eq(null), any(), any(), eq(30), eq(60)))
                .thenReturn(overview);

        assertThat(service.overview(1, null, null, null)).isSameAs(overview);
    }

    @Test
    void listCustomersReturnsPagedResult() {
        RetentionCustomer row = new RetentionCustomer(5L, 1, "AT_RISK", Instant.now(), 2,
                BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(0.7), 40);
        when(retention.retentionCustomers(any(), eq(false))).thenReturn(List.of(row));
        when(retention.countRetentionCustomers(any(), eq(false))).thenReturn(1L);

        PageResult<RetentionCustomer> result = service.customers(
                RetentionFilter.of(1, null, "at_risk", 30, null, 0, 30), false);

        assertThat(result.content()).containsExactly(row);
        assertThat(result.totalElements()).isEqualTo(1);
    }
}
