package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

/**
 * 生产排产权限控制类
 *
 * 操作权限规则：
 * - submit（提交排产）：仅 DRAFT 状态可用
 * - edit（编辑排产）：仅 DRAFT 状态可用
 * - schedule（排产确认）：仅 DRAFT 状态可用
 * - split（拆分排产）：仅 DRAFT 状态可用（防止绕过调厂审批）
 * - cancelSchedule（取消排产）：DRAFT 或 EFFECTIVE 状态可用
 * - createContract（签合同）：仅 EFFECTIVE 状态可用
 * - createMaterialReturn（创建核料单）：EFFECTIVE 或 CONTRACTED 且核料未完成时可用
 * - report（报工）：EFFECTIVE 或 CONTRACTED 状态可用
 */
@Getter
@Setter
@Accessors(chain = true)
public class ProductionScheduleAction implements Action {

    /**
     * 提交排产（DRAFT → EFFECTIVE）
     */
    private Allow submit = Allow.deny();

    /**
     * 编辑排产（仅 DRAFT 状态）
     */
    private Allow edit = Allow.deny();

    /**
     * 排产（首次确认排产）
     */
    private Allow schedule = Allow.deny();

    /**
     * 创建核料单
     */
    private Allow createMaterialReturn = Allow.deny();

    /**
     * 取消排产
     */
    private Allow cancelSchedule = Allow.deny();

    /**
     * 拆分排产（仅 DRAFT 状态，防止绕过调厂审批）
     */
    private Allow split = Allow.deny();

    /**
     * 签合同
     */
    private Allow createContract = Allow.deny();

    /**
     * 报工
     */
    private Allow report = Allow.deny();

    /**
     * 生产排产权限检查器
     *
     * 状态权限矩阵：
     * | 操作          | DRAFT | EFFECTIVE | CONTRACTED |
     * |--------------|-------|-----------|------------|
     * | 提交排产       | ✅    | ❌        | ❌         |
     * | 编辑排产       | ✅    | ❌        | ❌         |
     * | 拆分排产       | ✅    | ❌        | ❌         |
     * | 取消排产       | ✅    | ✅        | ❌         |
     * | 签合同         | ❌    | ✅        | ❌         |
     * | 报工           | ❌    | ✅        | ✅         |
     */
    @Component
    public static class ProductionScheduleActionChecker extends AbstractActionChecker<ProductionSchedule, ProductionScheduleAction> {

        @Override
        protected ProductionScheduleAction doAuthorize(ProductionSchedule schedule) {
            ProductionScheduleStatus status = schedule.getStatus();

            boolean isDraft = status == ProductionScheduleStatus.DRAFT;
            boolean isEffective = status == ProductionScheduleStatus.EFFECTIVE;
            boolean isContracted = status == ProductionScheduleStatus.CONTRACTED;

            return new ProductionScheduleAction()
                .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可以提交排产"))
                .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可以编辑排产"))
                .setSchedule(Allow.allowWhen(isDraft, "只有草稿状态可以排产"))
                .setCancelSchedule(Allow.allowWhen(isDraft || isEffective, "只有草稿或生效状态可以取消排产"))
                .setSplit(Allow.allowWhen(isDraft, "只有草稿状态可以拆分排产"))
                .setCreateContract(Allow.allowWhen(isEffective, "只有生效状态可以签合同"))
                .setCreateMaterialReturn(Allow.deny("核料已按走货管理，请从走货单发起"))
                .setReport(Allow.allowWhen(isEffective || isContracted, "只有生效或已签合同状态可以报工"));
        }
    }
}
