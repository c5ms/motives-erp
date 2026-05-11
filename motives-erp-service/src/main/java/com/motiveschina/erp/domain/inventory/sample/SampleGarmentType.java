package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.Getter;

/**
 * 样衣类型 - 按来源分类
 */
@Getter
public enum SampleGarmentType implements DomainEnum {
    /** 客户提供 */
    PROVIDED_BY_CUSTOMER,
    /** 自主开发 */
    SELF_DEVELOPED,
    /** 外采 */
    PURCHASED,
}