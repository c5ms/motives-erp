package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "bill_item")
@Getter
@Setter
@FieldNameConstants
public class BillItem extends AbstractDomainRoot {


    /**
     * 待结算账单ID
     */
     private Long billId;

    /**
     * po订单ID
     */
    @Column(name = "po_order_id")
    private Long poOrderId;

    /**
     * 颜色
     */
    @Column(name = "color", length = 50)
    private String color;
    /**
     *  合同价格
     */
    @Column(name = "contract_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractPrice = BigDecimal.ZERO;

    /**
     * 合同数量
     */
    @Column(name = "contract_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractQuantity = BigDecimal.ZERO;

    /**
     * 结算价格
     */
    @Column(name = "settlement_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementPrice = BigDecimal.ZERO;

    /**
     * 结算数量
     */
    @Column(name = "settlement_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementQuantity = BigDecimal.ZERO;


    /**
     * 备注
     */
    @Column(name = "remark", length = 200)
    private String remark;


}
