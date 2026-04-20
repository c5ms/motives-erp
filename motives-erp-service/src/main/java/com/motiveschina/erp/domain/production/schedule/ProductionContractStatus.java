package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 加工合同状态枚举
 * <p>
 * 状态流转规则：
 * - DRAFT → REVIEW：提交审批
 * - REVIEW → EFFECTIVE：审批通过
 * - REVIEW → REFUSE：审批驳回/撤回
 * - REFUSE → REVIEW：重新提交
 * - EFFECTIVE → REVOKED：撤销合同
 * - REVOKED → REVIEW：重新提交
 */
public enum ProductionContractStatus implements DomainEnum {
    DRAFT,
    REVIEW,
    EFFECTIVE,
    REFUSE,
    REVOKED
}
