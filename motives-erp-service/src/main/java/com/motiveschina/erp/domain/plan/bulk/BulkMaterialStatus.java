package com.motiveschina.erp.domain.plan.bulk;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 大货订单物料状态
 */
@Getter
@AllArgsConstructor
public enum BulkMaterialStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已确认
     */
    CONFIRMED,
    /**
     * 已撤销
     */
    CANCELED;

}
