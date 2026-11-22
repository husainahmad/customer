package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.RecordAiInsightCommand;
import com.harmoni.pos.customer.domain.model.InsightType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record RecordAiInsightRequest(Long customerId,
                                     @NotNull InsightType type,
                                     @NotBlank String title,
                                     String body,
                                     BigDecimal confidence,
                                     Instant generatedAt) {

    public RecordAiInsightCommand toCommand() {
        return new RecordAiInsightCommand(customerId, type, title, body, confidence, generatedAt);
    }
}
