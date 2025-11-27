package com.motiveschina.erp.domain.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialConsumption {

    /**
     * 成衣用量
     */
    private String garmentConsumption;

    /**
     * 物料用量
     */
    private String materialConsumption;
}
