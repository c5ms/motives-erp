package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.core.model.MaterialCheckProgress;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;


/**
 * 生产排产权限检查器
 *
 * 状态权限矩阵：
 * | 操作          | DRAFT | EFFECTIVE | CONTRACTED | TRANSFERRED |
 * |--------------|-------|-----------|------------|-------------|
 * | 提交排产       | ✅    | ❌        | ❌         | ❌          |
 * | 编辑排产       | ✅    | ❌        | ❌         | ❌          |
 * | 拆分排产       | ✅    | ❌        | ❌         | ❌          |
 * | 取消排产       | ✅    | ✅        | ❌         | ❌          |
 * | 签合同         | ❌    | ✅        | ❌         | ❌          |
 * | 创建核料单     | ❌    | ✅        | ✅         | ❌          |
 * | 报工           | ❌    | ✅        | ✅         | ❌          |
 */
@Component
public class ProductionScheduleActionChecker extends AbstractActionChecker<ProductionSchedule, ProductionScheduleAction> {

    @Override
    protected ProductionScheduleAction doAuthorize(ProductionSchedule schedule) {
        ProductionScheduleStatus status = schedule.getStatus();

        boolean isDraft = status == ProductionScheduleStatus.DRAFT;
        boolean isEffective = status == ProductionScheduleStatus.EFFECTIVE;
        boolean isContracted = status == ProductionScheduleStatus.CONTRACTED;
        boolean materialCheckPending = schedule.getMaterialCheckProgress() == MaterialCheckProgress.PENDING;

        return new ProductionScheduleAction()
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可以提交排产"))
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可以编辑排产"))
            .setSchedule(Allow.allowWhen(isDraft, "只有草稿状态可以排产"))
            .setCancelSchedule(Allow.allowWhen(isDraft || isEffective, "只有草稿或生效状态可以取消排产"))
            .setSplit(Allow.allowWhen(isDraft, "只有草稿状态可以拆分排产。如需更换工厂请使用调厂功能"))
            .setDelete(Allow.allowWhen(isDraft || isEffective, "只有草稿或生效状态可以删除排产"))
            .setCreateContract(Allow.allowWhen(isEffective, "只有生效状态可以签合同"))
            .setCreateMaterialReturn(Allow.allowWhen((isEffective || isContracted) && materialCheckPending,
                "只有生效或已签合同且核料未完成时可以创建核料单"))
            .setReport(Allow.allowWhen(isEffective || isContracted, "只有生效或已签合同状态可以报工"));
    }
}
