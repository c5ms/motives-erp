package com.motiveschina.erp.domain.sys.tax;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 税率明细项（JSON嵌入式）。
 * <p>
 * 用于保存单项税种名称和税率，嵌入在MonthlyTaxRate的rates字段中。
 * </p>
 */
@Data
public class TaxRateItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 税种名称（如：关税、增值税、消费税）
     */
    private String taxType;

    /**
     * 税率（小数，如 0.13 表示 13%）
     */
    private BigDecimal rate;
}