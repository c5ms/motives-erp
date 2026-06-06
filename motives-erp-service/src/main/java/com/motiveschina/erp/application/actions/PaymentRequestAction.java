package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Accessors(chain = true)
public class PaymentRequestAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow confirmPayment = Allow.deny();

    @Component
    public static class PaymentRequestActionChecker extends AbstractActionChecker<PaymentRequest, PaymentRequestAction> {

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
}
