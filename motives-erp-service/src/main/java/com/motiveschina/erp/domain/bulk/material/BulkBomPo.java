package com.motiveschina.erp.domain.bulk.material;

import lombok.Data;

@Data
public class BulkBomPo {

    private String po;

    private Integer quantity;

    public BulkBomPo merge(BulkBomPo other) {
        if (other == null) {
            return this;
        }
        if (this.quantity == null) {
            this.quantity = 0;
        }
        if (other.quantity == null) {
            other.quantity = 0;
        }
        this.quantity = this.quantity + other.quantity;
        return this;
    }

}
