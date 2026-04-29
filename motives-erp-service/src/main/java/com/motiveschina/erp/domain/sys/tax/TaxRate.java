package com.motiveschina.erp.domain.sys.tax;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

/**
 * 税率值对象。
 * <p>
 * 封装单个税率信息，包含税种名称和税率数值。
 * </p>
 */
@Getter
@Setter
public class TaxRate {

    /**
     * 税种名称（如：关税、增值税、消费税）
     */
    private String taxType;

    /**
     * 税率（小数，如 0.13 表示 13%）
     */
    private BigDecimal rate;

    public static TaxRate of(String taxType, BigDecimal rate) {
        TaxRate taxRate = new TaxRate();
        taxRate.setTaxType(taxType);
        taxRate.setRate(rate != null ? rate : BigDecimal.ZERO);
        return taxRate;
    }
}