package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Campaign;

public interface CreateCampaignUseCase {

    Campaign create(CreateCampaignCommand command);
}
