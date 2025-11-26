package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购类型枚举
 */
@Getter
@AllArgsConstructor
public enum MaterialSubmitStatus implements DomainEnum {
    NOT_SUBMITTED("not_submitted", "未提交"),
    SUBMITTED ("submitted", "已提交");

    private final String code;
    private final String label;
}
