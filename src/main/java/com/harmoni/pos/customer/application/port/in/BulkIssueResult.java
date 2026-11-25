package com.harmoni.pos.customer.application.port.in;

public record BulkIssueResult(long audienceId, int issued, int skipped, String status) {
}
