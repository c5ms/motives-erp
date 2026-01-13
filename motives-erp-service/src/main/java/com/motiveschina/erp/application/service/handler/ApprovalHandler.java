package com.motiveschina.erp.application.service.handler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;

import java.util.Optional;

public interface ApprovalHandler {

    Optional<DingApproval> startReview(AbstractDomainRoot domain , DingUser user);

    void approvalResult(DingApproval approval);
}
