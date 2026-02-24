package com.motiveschina.erp.domain.bulk.material;

import lombok.Data;

import java.io.Serializable;

@Data
public class BulkBomSize implements Serializable {

    private static final long serialVersionUID = 1L;

    private String size;

    private Integer quantity;

    public BulkBomSize merge(BulkBomSize other) {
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
