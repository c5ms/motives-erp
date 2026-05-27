package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出货线路枚举
 * <p>
 * 用于标记出货单的业务线路，表达发货方→收货方→买方的交易链条
 * </p>
 *
 */
public enum BusinessMode implements DomainEnum {

    /**
     * 国外生产物料出口：国内主体采购出口到国外主体供大货生产
     */
    MATERIAL_EXPORT_FOR_PRODUCTION,

    /**
     * 国内物料外销：国内主体采购物料直接销售给国外客户/工厂
     */
    MATERIAL_EXPORT_FOR_SALE,

    /**
     * 国外成衣走货：国外主体直接交付成衣给客户
     */
    OVERSEAS_BULK_DELIVERY,

    /**
     * 国内成衣出口：国内主体出口成衣给客户
     */
    DOMESTIC_BULK_EXPORT,
}
