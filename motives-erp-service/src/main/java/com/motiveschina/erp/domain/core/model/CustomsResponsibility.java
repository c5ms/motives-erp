package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报关责任方枚举
 * <p>
 * 用于表达报关责任归属，替代 Boolean 类型的 isOwnCustoms 字段。
 * 支持三种场景：我司报关、供应商报关、不需要报关（国内采购）。
 * </p>
 */
@Getter
@AllArgsConstructor
public enum CustomsResponsibility implements DomainEnum {
    OUR_COMPANY("我司报关"),
    SUPPLIER("供应商报关"),
    NOT_REQUIRED("不需要报关");

    private final String label;
}