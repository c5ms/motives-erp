package com.motiveschina.erp.domain.shared.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DomainConstants {

    /**
     * 定义业务领域下，浮点数计算精度
     * 用于：数量，金额，单价，总价 等 BigDecimal 场景
     */
    public static final int DECIMAL_PRECISION = 18;

    /**
     * 定义业务领域下，浮点数计算精度。
     * 用于：数量，金额，单价，总价 等 BigDecimal 场景
     */
    public static final int DECIMAL_SCALE = 8;


}
