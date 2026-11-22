package com.harmoni.pos.customer.domain.exception;

public class CampaignNotFoundException extends RuntimeException {

    public CampaignNotFoundException(long campaignId) {
        super("Campaign not found: " + campaignId);
    }
}
