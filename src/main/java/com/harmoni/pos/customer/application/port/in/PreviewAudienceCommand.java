package com.harmoni.pos.customer.application.port.in;

import java.math.BigDecimal;

public record PreviewAudienceCommand(long campaignId, Integer brandId, Integer storeId,
                                     String segment, Integer inactiveDays, BigDecimal minSpend,
                                     int page, int size, String createdBy) {
}
