package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;


@Component
public class ProductionScheduleActionChecker extends AbstractActionChecker<ProductionSchedule, ProductionScheduleAction> {

    @Override
    protected ProductionScheduleAction doAuthorize(ProductionSchedule schedule) {
        ProductionScheduleStatus status = schedule.getStatus();

        boolean isPending = status == ProductionScheduleStatus.PENDING;
        boolean isContractPending = status == ProductionScheduleStatus.CONTRACT_PENDING;
        boolean isContractEffective = status == ProductionScheduleStatus.CONTRACT_EFFECTIVE;
        boolean stockStatusPending = schedule.getStockStatus() == CompleteStatus.PENDING;
        boolean deliveryStatusComplete = schedule.getDeliveryStatus() == CompleteStatus.COMPLETED;

        return new ProductionScheduleAction()
            .setSchedule(Allow.allowWhen(
                isPending || isContractPending,
                "只有未排产或待签合同状态可以排产"
            ))
            .setCancelSchedule(Allow.allowWhen(
                isPending || isContractPending,
                "只有未排产或待签合同状态可以取消排产"
            ))
            .setCreateMaterialReturn(Allow.allowWhen(
                isContractEffective && stockStatusPending && deliveryStatusComplete,
                "只有合同生效、出运完成且核料未完成时可以创建核料单"
            ))
            .setTrack(Allow.allowWhen(
                true,
                "所有状态都可以追踪"
            ));
    }
}
