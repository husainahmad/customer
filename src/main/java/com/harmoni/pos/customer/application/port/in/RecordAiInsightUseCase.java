package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Insight;

public interface RecordAiInsightUseCase {

    Insight record(RecordAiInsightCommand command);
}
