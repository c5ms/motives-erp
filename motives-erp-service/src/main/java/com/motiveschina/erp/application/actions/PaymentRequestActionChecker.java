package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class PaymentRequestActionChecker extends AbstractActionChecker<PaymentRequest, PaymentRequestAction> {

    @Override
    protected PaymentRequestAction doAuthorize(PaymentRequest paymentRequest) {
        boolean isDraft = paymentRequest.getStatus() == PaymentRequestStatus.DRAFT;
        boolean isEffective = paymentRequest.getStatus() == PaymentRequestStatus.EFFECTIVE;

        var action = new PaymentRequestAction();
        action.setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft, "只有草稿可提交"));
        action.setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
        action.setConfirmPayment(Allow.allowWhen(isEffective, "只有已生效可确认付款"));
        return action;
    }
}
