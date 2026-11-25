package com.harmoni.pos.customer.application.port.in;

public interface IssueVouchersBulkUseCase {

    BulkIssueResult issue(IssueAudienceCommand command);
}
