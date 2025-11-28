package com.motiveschina.erp.domain.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialSize {

    /**
     * 成衣尺码
     */
    private String garmentSize;

    /**
     * 物料尺码
     */
    private String materialSize;
}
