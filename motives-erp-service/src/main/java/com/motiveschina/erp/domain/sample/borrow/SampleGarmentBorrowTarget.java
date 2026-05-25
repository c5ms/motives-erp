package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借样对象类型（身份域）
 */
@Getter
@AllArgsConstructor
public enum SampleGarmentBorrowTarget implements DomainEnum {
    /**
     * 客户
     */
    CUSTOMER,
    /**
     * 工厂
     */
    FACTORY,
    /**
     * 供应商
     */
    SUPPLIER
}
