package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 生产排产权限控制类
 * 
 * 操作权限规则：
 * - submit（提交排产）：仅 DRAFT 状态可用
 * - edit（编辑排产）：仅 DRAFT 状态可用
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
 * 删除排产（仅 DRAFT 或 EFFECTIVE 状态，且非最后一个排产）
     */
    private Allow delete = Allow.deny();

    /**
     * 报工
     */
    private Allow report = Allow.deny();

}
