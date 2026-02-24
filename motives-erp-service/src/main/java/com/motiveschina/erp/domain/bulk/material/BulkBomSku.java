package com.motiveschina.erp.domain.bulk.material;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Objects;

@Data
public class BulkBomSku implements Serializable {

    private String po;

    private String garmentColor;

    private String garmentSize;

    private Integer totalQuantity;

    @JsonIgnore
    public boolean isEmpty() {
        return this.getCode().equals("#-#-#");
    }

    @JsonIgnore
    public String getCode() {
        var parts = new ArrayList<String>();
        parts.add(Objects.requireNonNullElse(po, "#"));
        parts.add(Objects.requireNonNullElse(garmentColor, "#"));
        parts.add(Objects.requireNonNullElse(garmentSize, "#"));
        return StrUtil.join("-", parts);
    }

    public BulkBomSku merge(BulkBomSku other) {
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
