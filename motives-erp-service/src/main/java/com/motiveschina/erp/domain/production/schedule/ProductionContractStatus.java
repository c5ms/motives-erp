package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 加工合同状态枚举
 * <p>
 * 状态流转规则：
 * - DRAFT → REVIEWING：提交审批
 * - REVIEWING → EFFECTIVE：审批通过
 * - REVIEWING → REFUSED：审批驳回/撤回
 * - REVIEWING → INVALID：作废
 * - REFUSED → REVIEWING：重新提交
 * - EFFECTIVE → REVOKED：撤销合同
 * - REVOKED → REVIEWING：重新提交
 */
public enum ProductionContractStatus implements DomainEnum {
    DRAFT,
    REVIEWING,
    EFFECTIVE,
    REFUSED,
    REVOKED,
    INVALID
}
