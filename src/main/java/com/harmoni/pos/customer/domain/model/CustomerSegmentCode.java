package com.harmoni.pos.customer.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum CustomerSegmentCode {

    NEW("NEW", BigDecimal.ZERO),
    REGULAR("REGULAR", BigDecimal.valueOf(500)),
    LOYAL("LOYAL", BigDecimal.valueOf(2000)),
    VIP("VIP", BigDecimal.valueOf(10000));

    private final String code;
    private final BigDecimal minSpend;

    public static CustomerSegmentCode fromTotalSpend(BigDecimal totalSpend) {
        CustomerSegmentCode resolved = NEW;
        BigDecimal spend = totalSpend == null ? BigDecimal.ZERO : totalSpend;
        for (CustomerSegmentCode segment : values()) {
            if (spend.compareTo(segment.minSpend) >= 0) {
                resolved = segment;
            }
        }
        return resolved;
    }
}
