package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CampaignPerformance;

public interface GetCampaignPerformanceUseCase {

    CampaignPerformance performance(long campaignId);
}
