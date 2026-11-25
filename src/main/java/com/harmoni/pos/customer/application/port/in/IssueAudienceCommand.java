package com.harmoni.pos.customer.application.port.in;

public record IssueAudienceCommand(long audienceId, Boolean confirmed, String approvedBy) {
}
