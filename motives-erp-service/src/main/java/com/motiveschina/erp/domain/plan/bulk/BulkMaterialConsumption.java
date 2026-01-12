package com.motiveschina.erp.domain.plan.bulk;

import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class BulkMaterialConsumption {

    /**
     * 成衣尺码
     */
    private String garmentSize;

    /**
     * 物料用量
     */
    private BigDecimal materialConsumption;

    public void setGarmentSize(String garmentSize) {
        this.garmentSize = DomainUtils.normalizeSize(garmentSize);
    }
}
