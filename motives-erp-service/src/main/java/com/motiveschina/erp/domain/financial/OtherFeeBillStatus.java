package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 其他费用单据状态
 */
@Getter
@AllArgsConstructor
public enum OtherFeeBillStatus implements DomainEnum {
    DRAFT("草稿"),
    SUBMITTED("已提交");

    private final String label;
}
