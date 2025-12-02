package com.motiveschina.erp.domain.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialConsumption {

    /**
     * 成衣尺码
     */
    private String garmentSize;

    /**
     * 物料用量
     */
    private BigDecimal materialConsumption;
}
