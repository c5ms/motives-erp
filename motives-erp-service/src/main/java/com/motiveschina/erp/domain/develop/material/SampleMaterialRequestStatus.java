package com.motiveschina.erp.domain.develop.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 样料申请单状态
 */
public enum SampleMaterialRequestStatus implements DomainEnum {
    PENDING,           // 未完成
    COMPLETED          // 已完成
}