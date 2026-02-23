package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购进展
 */
@Getter
@AllArgsConstructor
public enum BulkMaterialProgress implements DomainEnum {
    /**
     * 待采购
     */
    PENDING(false),
    /**
     * 采购中
     */
    ONGOING(true),
    /**
     * 已完成
     */
    COMPLETED(true),
    /**
     * 不采购
     */
    EXEMPT(false);

    private final boolean purchased;

}
