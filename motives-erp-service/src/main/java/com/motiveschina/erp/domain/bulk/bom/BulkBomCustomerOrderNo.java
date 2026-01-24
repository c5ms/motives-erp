package com.motiveschina.erp.domain.bulk.bom;

import lombok.Data;

@Data
public class BulkBomCustomerOrderNo {

    private String customerOrderNo;

    private Integer quantity;

    public BulkBomCustomerOrderNo merge(BulkBomCustomerOrderNo other) {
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
