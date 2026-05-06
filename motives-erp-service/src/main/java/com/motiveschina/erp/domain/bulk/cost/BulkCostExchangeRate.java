package com.motiveschina.erp.domain.bulk.cost;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class BulkCostExchangeRate implements Serializable {

    private String currency;

    private BigDecimal rate;

    public boolean hasRate() {
        return rate != null && rate.compareTo(BigDecimal.ZERO) > 0;
    }
}
