package com.motiveschina.erp.domain.purchase;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 表示物料被满足的情况，比如：采购订单的物料被采购了，或者调拨的物料被调拨了
 */
@Table(name = "material_requirement_fulfill")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialFulfill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "requirement_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private MaterialRequirement requirement;

    @Column(name = "type", nullable = false, length = 20)
    private MaterialFulfillType type;

    // TODO 研究下，是用采购订单id，还是采购订单no，抑或设计一个类似OrderNo的值对象来处理？
    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @Column(name = "purchase_item_id")
    private Long purchaseItemId;

    @Column(name = "transfer_order_id")
    private Long transferOrderId;

    @Column(name = "qty", nullable = false, precision = 22, scale = 4)
    private BigDecimal qty = BigDecimal.valueOf(0);

    public static MaterialFulfill purchase(MaterialRequirement requirement, Long purchaseOrderId, Long purchaseOrderItemId, BigDecimal quantity) {
        var fulfillment = new MaterialFulfill();
        fulfillment.setRequirement(requirement);
        fulfillment.setType(MaterialFulfillType.PURCHASE);
        fulfillment.setPurchaseOrderId(purchaseOrderId);
        fulfillment.setPurchaseItemId(purchaseOrderItemId);
        fulfillment.setQty(quantity);
        return fulfillment;
    }

    public static MaterialFulfill transfer(MaterialRequirement requirement, Long transferOrderId, BigDecimal quantity) {
        var fulfillment = new MaterialFulfill();
        fulfillment.setRequirement(requirement);
        fulfillment.setType(MaterialFulfillType.TRANSFER);
        fulfillment.setTransferOrderId(transferOrderId);
        fulfillment.setQty(quantity);
        return fulfillment;
    }

}
