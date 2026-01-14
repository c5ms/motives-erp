package com.motiveschina.erp.domain.plan.bulk;

import lombok.Data;

@Data
public class BulkPlanColor {

    private String color;

    private Integer quantity;

    public BulkPlanColor merge(BulkPlanColor other) {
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
