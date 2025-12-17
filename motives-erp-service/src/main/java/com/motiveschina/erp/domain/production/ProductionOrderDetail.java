package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 加工明细
 * <p>
 * 针对生产需求（ProductionRequirement）中的订单 SKU 级别，设置具体到这个加工厂的加工数量。
 * 每个加工明细对应一个生产需求和一个订单项（SalesOrderItem），即一个 SKU。
 */
@Entity
@Table(name = "production_order_detail")
@Getter
@Setter
@FieldNameConstants
public class ProductionOrderDetail extends AbstractDomainRoot {

    /**
     * 生产需求ID
     */
    @Column(name = "production_requirement_id", nullable = false)
    private Long productionRequirementId;

    /**
     * 销售订单ID
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 销售订单项ID
     * <p>
     * 对应订单的 SKU 级别（款式-颜色-尺码）。
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 款号
     */
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 加工数量
     * <p>
     * 针对该订单 SKU 的具体加工数量，可以小于或等于需求数量。
     */
    @Column(name = "quantity", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 加工项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_item_id", nullable = false)
    private ProductionOrderItem productionOrderItem;

}
