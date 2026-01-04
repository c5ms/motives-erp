package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class BulkMaterialColor {

    /**
     * 成衣颜色
     */
    private String garmentColor;

    /**
     * 物料颜色
     */
    private String materialColor;

    public void setGarmentColor(String garmentColor) {
        this.garmentColor = DomainUtils.normalizeColor(garmentColor);
    }

    public void setMaterialColor(String materialColor) {
        this.materialColor = DomainUtils.normalizeColor(materialColor);
    }
}
