package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class BulkMaterialSize {

    /**
     * 成衣尺码
     */
    private String garmentSize;

    /**
     * 物料尺码
     */
    private String materialSize;


    public void setGarmentSize(String garmentSize) {
        this.garmentSize = DomainUtils.normalizeSize(garmentSize);
    }

    public void setMaterialSize(String materialSize) {
        this.materialSize = DomainUtils.normalizeSize(materialSize);
    }
}
