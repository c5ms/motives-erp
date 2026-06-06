package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementStatus;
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
public class LogisticsSettlementAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow createPaymentRequest = Allow.deny();

    @Component
    public static class LogisticsSettlementActionChecker
        extends AbstractActionChecker<LogisticsSettlement, LogisticsSettlementAction> {

        @Override
        protected LogisticsSettlementAction doAuthorize(LogisticsSettlement settlement) {
            boolean isDraft = settlement.getStatus() == LogisticsSettlementStatus.DRAFT;
            boolean isCanceled = settlement.getStatus() == LogisticsSettlementStatus.CANCELED;
            boolean isEffective = settlement.getStatus() == LogisticsSettlementStatus.EFFECTIVE;
            boolean notPaid = !Boolean.TRUE.equals(settlement.getIsPaid());
            boolean notLinked = settlement.getPaymentRequest() == null;

            var action = new LogisticsSettlementAction();
            action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
            action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
            action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
            action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
            action.setCreatePaymentRequest(Allow.allowWhen(isEffective && notPaid && notLinked, "只有生效且未付款未关联可创建付款申请"));
            return action;
        }
    }
}
