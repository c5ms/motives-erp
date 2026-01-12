package com.motiveschina.erp.domain.plan.bulk;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

import java.util.ArrayList;
import java.util.Objects;

@Data
public class BulkPlanSku {

    private String customerOrderNo;

    private String garmentColor;

    private String garmentSize;

    private Integer totalQuantity;

    public boolean isEmpty() {
        return this.getCode().equals("#-#-#");
    }

    public String getCode() {
        var parts = new ArrayList<String>();
        parts.add(Objects.requireNonNullElse(customerOrderNo, "#"));
        parts.add(Objects.requireNonNullElse(garmentColor, "#"));
        parts.add(Objects.requireNonNullElse(garmentSize, "#"));
        return StrUtil.join("-", parts);
    }

    public BulkPlanSku merge(BulkPlanSku other) {
        if (other == null) {
            return this;
        }
        if (this.totalQuantity == null) {
            this.totalQuantity = 0;
        }
        if (other.totalQuantity == null) {
            other.totalQuantity = 0;
        }
        this.totalQuantity = this.totalQuantity + other.totalQuantity;
        return this;
    }

}
