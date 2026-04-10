package com.motiveschina.erp.domain.bulk.vas;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
public class VasBomSku implements Serializable {

    private String po;

    private String garmentColor;

    private String garmentSize;

    private Integer totalQuantity;

    /**
     * 关联的 BulkOrderItem ID 列表（用于追溯、展示来源）
     */
    private List<Long> bulkOrderItemIds = new ArrayList<>();

    @JsonIgnore
    public boolean isEmpty() {
        return po == null && garmentColor == null && garmentSize == null;
    }

    @JsonIgnore
    public String getCode() {
        var parts = new ArrayList<String>();
        parts.add(Objects.requireNonNullElse(po, "#"));
        parts.add(Objects.requireNonNullElse(garmentColor, "#"));
        parts.add(Objects.requireNonNullElse(garmentSize, "#"));
        return StrUtil.join("-", parts);
    }

    public void addBulkOrderItemId(Long id) {
        if (id != null) {
            this.bulkOrderItemIds.add(id);
        }
    }

    public VasBomSku merge(VasBomSku other) {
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
        if (other.bulkOrderItemIds != null) {
            this.bulkOrderItemIds.addAll(other.bulkOrderItemIds);
        }
        return this;
    }
}

