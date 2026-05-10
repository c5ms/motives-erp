package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.Getter;

/**
 * 借样对象 - 按借样对象分类
 */
@Getter
public enum BorrowObjectType implements DomainEnum {
    /** 客户 */
    CUSTOMER,
    /** 工厂 */
    FACTORY,
    /** 供应商 */
    SUPPLIER,
}