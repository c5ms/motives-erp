package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * 加工项
 * <p>
 * 加工单的明细项，对应生产计划（ProductionPlan）。
 * 每个加工项对应一个生产计划，通过加工明细（ProductionOrderDetail）设置具体订单 SKU 的加工数量。
 */
@Entity
@Table(name = "production_order_item")
@Getter
@Setter
@FieldNameConstants
public class ProductionOrderItem extends AbstractDomainRoot {

    /**
     * 生产计划ID
     */
    @Column(name = "production_plan_id", nullable = false)
    private Long productionPlanId;

    /**
     * 销售订单
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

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
     * 加工单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    /**
     * 加工明细
     * <p>
     * 针对该生产计划中的订单 SKU，设置具体的加工数量。
     */
    @OneToMany(mappedBy = "productionOrderItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionOrderDetail> details = new ArrayList<>();

}
