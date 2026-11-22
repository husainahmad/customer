package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;

public record CustomerSegment(Long id, Long customerId, String segmentCode, BigDecimal score) {
}
