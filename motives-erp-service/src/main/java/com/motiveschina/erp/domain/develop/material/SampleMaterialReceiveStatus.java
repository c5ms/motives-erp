package com.motiveschina.erp.domain.develop.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 样料收货状态（执行域）
 * <p>
 * 收货流程的独立状态维度，与采购状态正交
 * </p>
 */
public enum SampleMaterialReceiveStatus implements DomainEnum {
    /**
     * 待收货 - 等待物料到达
     */
    PENDING_RECEIVE,
    /**
     * 已收货 - 物料已入库
     */
    RECEIVED,
    /**
     * 已完成 - 收货完毕，流程结束
     */
    COMPLETED
}
