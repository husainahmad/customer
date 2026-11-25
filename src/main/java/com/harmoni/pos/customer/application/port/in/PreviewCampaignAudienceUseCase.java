package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CampaignAudience;

public interface PreviewCampaignAudienceUseCase {

    CampaignAudience preview(PreviewAudienceCommand command);
}
