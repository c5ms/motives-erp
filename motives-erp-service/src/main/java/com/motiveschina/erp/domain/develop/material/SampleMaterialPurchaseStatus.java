package com.motiveschina.erp.domain.develop.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 样料采购状态（执行域）
 * <p>
 * 采购流程的独立状态维度，与收货状态正交
 * </p>
 */
public enum SampleMaterialPurchaseStatus implements DomainEnum {
    /**
     * 待采购 - 申请单创建后的初始状态
     */
    PENDING_PURCHASE,
    /**
     * 已采购 - 已向供应商下单采购
     */
    PURCHASED,
    /**
     * 已取消 - 采购取消
     */
    CANCELLED
}
