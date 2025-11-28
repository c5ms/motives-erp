package com.motiveschina.erp.domain.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderMaterialColor {

    /**
     * 成衣颜色
     */
    private String garmentColor;

    /**
     * 物料颜色
     */
    private String materialColor;
}
