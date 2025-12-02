package com.motiveschina.erp.domain.order;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class SalesOrderBudget {

    /**
     * 单件加工费
     */
    private BigDecimal processingFee;

    /**
     * 单件物料费
     */
    private BigDecimal materialFee;

    /**
     * 单件运输费
     */
    private BigDecimal shippingFee;

    /**
     * 单件管理费
     */
    private BigDecimal managementFee;

    /**
     * 单件其他费
     */
    private BigDecimal otherFee;

    /**
     * 单件总费用
     */
    private BigDecimal totalFee;

    /**
     * gp
     */
    private BigDecimal gp;

}
