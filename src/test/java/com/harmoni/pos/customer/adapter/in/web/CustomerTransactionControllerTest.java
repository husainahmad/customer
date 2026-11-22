package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionResult;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionUseCase;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerTransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerTransactionControllerTest {

    private static final String REQUEST = """
            {
              "orderId": 41,
              "customerId": 7,
              "storeId": 2,
              "totalAmount": 25.00,
              "paidAt": 1763683200000,
              "items": [{"productId": 3, "categoryId": 1, "amount": 25.00, "discountAmount": 0}]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecordCustomerTransactionUseCase useCase;

    @Test
    void record_createdTransaction_returnsOkWithCreatedTrue() throws Exception {
        CustomerTransaction transaction = new CustomerTransaction(9L, 41, 7L, 2,
                new BigDecimal("25.00"), Instant.parse("2026-11-21T04:00:00Z"), List.of(), Instant.now());
        when(useCase.record(any())).thenReturn(new CustomerTransactionResult(transaction, true));

        mockMvc.perform(post("/internal/v1/customer-transactions")
                        .contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.orderId").value(41))
                .andExpect(jsonPath("$.created").value(true));
    }

    @Test
    void record_replayedTransaction_returnsOkWithCreatedFalse() throws Exception {
        CustomerTransaction transaction = new CustomerTransaction(9L, 41, 7L, 2,
                new BigDecimal("25.00"), Instant.parse("2026-11-21T04:00:00Z"), List.of(), Instant.now());
        when(useCase.record(any())).thenReturn(new CustomerTransactionResult(transaction, false));

        mockMvc.perform(post("/internal/v1/customer-transactions")
                        .contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(false));
    }

    @Test
    void record_missingOrderId_returnsValidationError() throws Exception {
        mockMvc.perform(post("/internal/v1/customer-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"totalAmount\": 25.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
