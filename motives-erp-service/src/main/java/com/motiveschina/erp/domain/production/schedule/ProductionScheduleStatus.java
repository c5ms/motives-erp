package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产排产状态
 */
public enum ProductionScheduleStatus implements DomainEnum {
    PENDING,          // 待排产（大货订单提交时创建）
    CONTRACT_PENDING, // 已排产/待签合同（确认工厂、交期、单价后）
    CONTRACT_DRAFT,   // 合同草稿（创建合同后）
    CONTRACT_EFFECTIVE, // 合同已生效（合同生效后）
    TRANSFERRED     // 已调厂（整单调厂后原排产标记为此状态）
}
