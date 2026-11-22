package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.CustomerIdentityResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.CustomerMetricResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.LinkCustomerIdentityRequest;
import com.harmoni.pos.customer.application.port.in.GetCustomerMetricsUseCase;
import com.harmoni.pos.customer.application.port.in.ResolveCustomerIdentityUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/growth/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Growth", description = "Customer metrics and segmentation")
public class CustomerGrowthController {

    private final GetCustomerMetricsUseCase getCustomerMetricsUseCase;
    private final ResolveCustomerIdentityUseCase resolveCustomerIdentityUseCase;

    @Operation(summary = "Get customer metrics and segment")
    @GetMapping("/{customerId}/metrics")
    public CustomerMetricResponse metrics(@PathVariable long customerId) {
        return CustomerMetricResponse.from(getCustomerMetricsUseCase.getMetrics(customerId));
    }

    @Operation(summary = "Link an external identity (phone, device) to a customer")
    @PostMapping("/identities")
    public CustomerIdentityResponse linkIdentity(@Valid @RequestBody LinkCustomerIdentityRequest request) {
        return CustomerIdentityResponse.from(resolveCustomerIdentityUseCase.link(
                request.provider(), request.externalId(), request.customerId()));
    }

    @Operation(summary = "Resolve a customer by external identity")
    @GetMapping("/identities/{provider}/{externalId}")
    public CustomerIdentityResponse identity(@PathVariable String provider, @PathVariable String externalId) {
        return CustomerIdentityResponse.from(resolveCustomerIdentityUseCase.find(provider, externalId));
    }
}
