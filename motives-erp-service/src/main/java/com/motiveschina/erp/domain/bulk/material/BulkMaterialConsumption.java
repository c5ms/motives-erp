package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@FieldNameConstants
public class BulkMaterialConsumption implements Serializable {

    /**
     * 成衣尺码
     */
    private String garmentSize;

    /**
     * 订料单耗
     */
    private BigDecimal orderConsumption;

    public void setGarmentSize(String garmentSize) {
        this.garmentSize = DomainUtils.normalizeSize(garmentSize);
    }
}
