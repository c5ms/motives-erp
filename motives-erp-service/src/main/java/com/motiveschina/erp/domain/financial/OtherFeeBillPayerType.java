package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 其他费用单据付款方类型
 */
@Getter
@AllArgsConstructor
public enum OtherFeeBillPayerType implements DomainEnum {
    SELF_COMPANY("本公司");

    private final String label;
}

