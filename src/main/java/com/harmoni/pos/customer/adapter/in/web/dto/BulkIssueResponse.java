package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.BulkIssueResult;

public record BulkIssueResponse(long audienceId, int issued, int skipped, String status) {

    public static BulkIssueResponse from(BulkIssueResult r) {
        return new BulkIssueResponse(r.audienceId(), r.issued(), r.skipped(), r.status());
    }
}
