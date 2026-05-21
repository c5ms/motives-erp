package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产排产状态
 * <p>
 * 状态流转规则：
 * - DRAFT → EFFECTIVE：用户提交排产（需校验工厂、交期、单价、数量）
 * - EFFECTIVE → CONTRACTED：合同生效后自动变更
 * - * → TRANSFERRED：调厂申请审批通过后
 * - TRANSFERRED → EFFECTIVE：撤销调厂后恢复
 * <p>
 * 业务规则：
 * - DRAFT 状态：可编辑、可拆分、可删除
 * - EFFECTIVE 状态：禁止拆分（必须走调厂），可签合同
 * - CONTRACTED 状态：禁止拆分、禁止取消，可调厂
 * - TRANSFERRED 状态：禁止所有操作
 */
public enum ProductionScheduleStatus implements DomainEnum {
    DRAFT,          // 草稿（订单提交后自动创建，可编辑/拆分/删除）
    EFFECTIVE,      // 生效（用户提交排产后确认，禁止拆分，可签合同）
    CONTRACTED,     // 已签合同（合同生效后，禁止拆分/取消，可调厂）
    TRANSFERRED     // 已调厂（调厂申请生效后，禁止所有操作）
}
