package com.motiveschina.erp.domain.plan.bulk;

import lombok.Data;

@Data
public class BulkPlanCustomerOrderNo {

    private String customerOrderNo;

    private Integer quantity;

    public BulkPlanCustomerOrderNo merge(BulkPlanCustomerOrderNo other) {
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
