package com.motiveschina.erp.domain.plan.bulk;

import lombok.Data;

@Data
public class BulkPlanSize {

    private String size;

    private Integer quantity;

    public BulkPlanSize merge(BulkPlanSize other) {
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
