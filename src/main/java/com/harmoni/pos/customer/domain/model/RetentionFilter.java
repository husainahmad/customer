package com.harmoni.pos.customer.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;

/**
 * Filters shared by retention reads and campaign audience previews.
 * {@code brandId} isolates franchises; {@code storeId} narrows to one outlet.
 */
public record RetentionFilter(
        Integer brandId,
        Integer storeId,
        String segment,
        Integer inactiveDays,
        BigDecimal minSpend,
        int page,
        int size) {

    public static RetentionFilter of(Integer brandId, Integer storeId, String segment,
                                     Integer inactiveDays, BigDecimal minSpend, int page, int size) {
        return new RetentionFilter(brandId, storeId, normalize(segment), inactiveDays, minSpend,
                Math.max(page, 0), clamp(size));
    }

    @JsonIgnore
    public long offset() {
        return (long) page * size;
    }

    private static int clamp(int size) {
        if (size < 1) {
            return 30;
        }
        return Math.min(size, 200);
    }

    private static String normalize(String segment) {
        return segment == null || segment.isBlank() ? null : segment.trim().toUpperCase();
    }
}
