package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.application.port.in.GetCustomerUseCase;
import com.harmoni.pos.customer.application.port.in.IssueCustomerTokenUseCase;
import com.harmoni.pos.customer.domain.exception.CustomerNotFoundException;
import com.harmoni.pos.customer.domain.model.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerTokenController.class)
class CustomerTokenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetCustomerUseCase getCustomerUseCase;

    @MockitoBean
    private IssueCustomerTokenUseCase issueCustomerTokenUseCase;

    private static final String BODY = "{\"customerId\":7,\"phone\":\"08123456789\"}";

    @Test
    void issue_validPhone_returnsToken() throws Exception {
        Customer customer = new Customer(7L, 1, "Ahmad", "08123456789", "a@example.com", null, null);
        when(getCustomerUseCase.getCustomer(7L)).thenReturn(customer);
        when(issueCustomerTokenUseCase.issue(any())).thenReturn("signed.jwt.token");

        mockMvc.perform(post("/internal/v1/customer-token")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("signed.jwt.token"));
    }

    @Test
    void issue_phoneMismatch_returns400() throws Exception {
        Customer customer = new Customer(7L, 1, "Ahmad", "08111111111", "a@example.com", null, null);
        when(getCustomerUseCase.getCustomer(7L)).thenReturn(customer);

        mockMvc.perform(post("/internal/v1/customer-token")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void issue_unknownCustomer_returns404() throws Exception {
        when(getCustomerUseCase.getCustomer(7L)).thenThrow(new CustomerNotFoundException(7L));

        mockMvc.perform(post("/internal/v1/customer-token")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"));
    }
}
