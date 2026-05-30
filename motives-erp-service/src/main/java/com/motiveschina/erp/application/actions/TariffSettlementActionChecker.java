package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.tariff.TariffSettlement;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class TariffSettlementActionChecker extends AbstractActionChecker<TariffSettlement, TariffSettlementAction> {

    @Override
    protected TariffSettlementAction doAuthorize(TariffSettlement settlement) {
        boolean isDraft = settlement.getStatus() == TariffSettlementStatus.DRAFT;
        boolean isEffective = settlement.getStatus() == TariffSettlementStatus.EFFECTIVE;
        boolean isPaid = Boolean.TRUE.equals(settlement.getIsPaid());
        boolean hasPaymentRequest = settlement.getPaymentRequest() != null;
        boolean hasUnifiedCode = settlement.getCompany() != null
            && settlement.getCompany().getUnifiedCode() != null;
        boolean hasShipments = settlement.getShipmentCount() != null
            && settlement.getShipmentCount() > 0;

        var action = new TariffSettlementAction();
        action.setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"));
        action.setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"));
        action.setAddShipment(Allow.allowWhen(isDraft, "只有草稿可添加出货单"));
        action.setRemoveShipment(Allow.allowWhen(isDraft, "只有草稿可移除出货单"));
        action.setSubmit(Allow.allowWhen(isDraft, "只有草稿可提交"));
        action.setRevoke(Allow.allowWhen(isEffective && !isPaid, "只有已生效且未付款可撤销"));
        action.setAttachPayment(Allow.allowWhen(isEffective && !isPaid && !hasPaymentRequest, "只有已生效且未付款且未关联可关联付款申请"));
        action.setDetachPayment(Allow.allowWhen(hasPaymentRequest && !isPaid, "已关联且未付款可解除付款申请"));
        return action;
    }
}