package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 成本类型
 * <p>
 * 财务科目枚举，支持RAW/MARKUP细分，覆盖所有成本场景。
 * </p>
 */
public enum CostType implements DomainEnum {
    // 物料相关
    FABRIC_RAW,        // 面料原始成本
    FABRIC_MARKUP,     // 面料加价成本
    ACCESSORY_RAW,     // 辅料原始成本
    ACCESSORY_MARKUP,  // 辅料加价成本

    // 加工相关
    PROCESSING_RAW,    // 加工费原始成本
    PROCESSING_MARKUP, // 加工费加价成本

    // 运输相关
    FREIGHT,           // 运费
    ORIGIN_PORT_FEE,   // 起运港费用
    DEST_PORT_FEE,     // 目的港费用

    // 其他相关
    TAX,               // 税金
    COMMISSION1,       // 佣金1
    COMMISSION2,       // 佣金2
    OTHER;             // 其他费用

    public boolean isLogisticsFee() {
        return this == FREIGHT || this == ORIGIN_PORT_FEE || this == DEST_PORT_FEE;
    }

    public boolean isMarkup() {
        return this == FABRIC_MARKUP || this == ACCESSORY_MARKUP || this == PROCESSING_MARKUP;
    }
}
