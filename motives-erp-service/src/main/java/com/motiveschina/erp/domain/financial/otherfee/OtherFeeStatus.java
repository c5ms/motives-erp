package com.motiveschina.erp.domain.financial.otherfee;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 其他费用状态
 * 定位：领域层枚举
 * 职责：定义费用生命周期状态
 */
@Getter
@AllArgsConstructor
public enum OtherFeeStatus implements DomainEnum {
    DRAFT("草稿"),
    SUBMITTED("已提交");

    private final String label;

}
