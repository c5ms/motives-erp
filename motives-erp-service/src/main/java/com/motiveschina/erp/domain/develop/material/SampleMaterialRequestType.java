package com.motiveschina.erp.domain.develop.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 样料申请类型
 */
public enum SampleMaterialRequestType implements DomainEnum {
    SAMPLE_BUY,      // 调样（从供应商买现成物料）
    SAMPLE_CUSTOM,   // 放样（在供应商定制制作）
    CUSTOMER_PROVIDED // 客供料（客户提供物料）
}