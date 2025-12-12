package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;

@Entity
@Table(name = "settlement_primary_cost")
@Getter
@Setter
@FieldNameConstants
public class SettlementPrimaryCost extends AbstractDomainRoot {

    /**
     * 待结算项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

    /**
     * 销售订单号
     */
    @Column(name = "sales_order_id")
    private Long salesOrderId;

    /**
     * 面料明细ID
     */
    @Column(name = "fabric_item_id")
    private Long fabricItemId;

    /**
     * 辅料明细ID
     */
    @Column(name = "accessory_item_id")
    private Long accessoryItemId;

    /**
     * 生产明细ID
     */
    @Column(name = "fabric_item_id")
    private Long productionItemId;

    /**
     * 出运明细ID
     */
    @Column(name = "shipping_item_id")
    private Long shippingItemId;

    /**
     *  合同单价
     */
    @Column(name = "contract_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractPrice = BigDecimal.ZERO;

    /**
     * 合同数量
     */
    @Column(name = "contract_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractQuantity = BigDecimal.ZERO;

    /**
     * 结算单价
     */
    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * 结算数量
     */
    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 备注
     */
    @Column(name = "remark", length = 200)
    private String remark;

}
