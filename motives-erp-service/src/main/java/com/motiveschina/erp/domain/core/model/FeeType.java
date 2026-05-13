package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 费用类型枚举
 * <p>
 * 统一费用类型分类，涵盖物流费用和其他费用，支持财务科目自动推导。
 * </p>
 */
@Getter
@AllArgsConstructor
public enum FeeType implements DomainEnum {
    // 运费（财务科目：FREIGHT）
    OCEAN_FREIGHT("海运费", CostType.FREIGHT),
    AIR_FREIGHT("空运费", CostType.FREIGHT),
    INTERNATIONAL_LAND_FREIGHT("国际陆运费", CostType.FREIGHT),
    CONTAINER_MODIFICATION_FEE("改箱费", CostType.FREIGHT),

    // 起运港费用（财务科目：ORIGIN_PORT_FEE）
    ORIGIN_PORT_MISC_FEE("起运港杂费", CostType.ORIGIN_PORT_FEE),
    CUSTOMS_CLEARANCE_FEE("报关费", CostType.ORIGIN_PORT_FEE),
    INSURANCE_FEE("保险费", CostType.ORIGIN_PORT_FEE),
    YARD_LOADING_FEE("场地装箱费", CostType.ORIGIN_PORT_FEE),
    INLAND_TRUCKING_FEE("内陆拖车费", CostType.ORIGIN_PORT_FEE),
    ABNORMAL_FEE("非正常费用", CostType.ORIGIN_PORT_FEE),
    OTHER_MISC_FEE("其它杂费", CostType.ORIGIN_PORT_FEE),

    // 目的港费用（财务科目：DEST_PORT_FEE）
    DEMURRAGE_FEE("滞箱费", CostType.DEST_PORT_FEE),
    DEST_STORAGE_FEE("目的港堆存费", CostType.DEST_PORT_FEE),
    DEST_PORT_MISC_FEE("目的港费用", CostType.DEST_PORT_FEE),
    CHASSIS_FEE("底盘费", CostType.DEST_PORT_FEE),

    // 其他费用（财务科目：OTHER）
    INSPECTION_FEE("检品费", CostType.OTHER),
    EXPRESS_FEE("快递费", CostType.OTHER),
    OTHER("其他费用", CostType.OTHER),
        // 采购检测费用（财务科目：OTHER）
    GARMENT_TESTING_FEE("成衣检测费", CostType.OTHER),
    FABRIC_TESTING_FEE("面料检测费", CostType.OTHER),
    ACCESSORY_TESTING_FEE("辅料检测费", CostType.OTHER);

    private final String label;
    private final CostType costType;

}
