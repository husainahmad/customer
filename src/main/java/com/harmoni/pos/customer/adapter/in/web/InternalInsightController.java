package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.InsightResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RecordAiInsightRequest;
import com.harmoni.pos.customer.application.port.in.RecordAiInsightUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/insights")
@RequiredArgsConstructor
public class InternalInsightController {

    private final RecordAiInsightUseCase recordAiInsightUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InsightResponse record(@Valid @RequestBody RecordAiInsightRequest request) {
        return InsightResponse.from(recordAiInsightUseCase.record(request.toCommand()));
    }
}
