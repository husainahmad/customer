package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.CustomerTransactionResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RecordCustomerTransactionRequest;
import com.harmoni.pos.customer.application.port.in.CustomerTransactionResult;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/customer-transactions")
@RequiredArgsConstructor
@Tag(name = "Customer Transactions", description = "Order-created events driving the customer growth domain")
public class CustomerTransactionController {

    private final RecordCustomerTransactionUseCase recordCustomerTransactionUseCase;

    @Operation(summary = "Record an order-created transaction",
            description = "Idempotent by orderId: a replay returns the original transaction with created=false.")
    @PostMapping
    public ResponseEntity<CustomerTransactionResponse> record(
            @Valid @RequestBody RecordCustomerTransactionRequest request) {
        CustomerTransactionResult result = recordCustomerTransactionUseCase.record(request.toCommand());
        return ResponseEntity.ok(CustomerTransactionResponse.from(result));
    }
}
