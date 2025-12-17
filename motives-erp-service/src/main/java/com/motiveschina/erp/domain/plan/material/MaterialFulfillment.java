package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 物料满足
 * <p>
 * 记录 MaterialRequirement 最终满足状态的实体，涵盖补给来源,同步记录满足数量、完成时间、未满足缺口等信息，形成 "需求 - 采购/补给 - 闭环" 的管理记录。
 */
@Table(name = "material_fulfillment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialFulfillment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "requirement_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private MaterialRequirement requirement;

    @Column(name = "sales_order_material_id", nullable = false)
    private Long salesOrderMaterialId;

    @Column(name = "type", nullable = false, length = 20)
    private MaterialFulfillmentType type;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @Column(name = "purchase_item_id")
    private Long purchaseItemId;

    @Column(name = "purchase_detail_id")
    private Long purchaseDetailId;

    @Column(name = "transfer_order_id")
    private Long transferOrderId;

    @Column(name = "qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty = BigDecimal.valueOf(0);

    public static MaterialFulfillment purchase(Long purchaseOrderId,
                                               Long purchaseOrderItemId,
                                               Long purchaseOrderDetailId,
                                               BigDecimal quantity) {
        if (purchaseOrderId == null || purchaseOrderItemId == null || purchaseOrderDetailId == null) {
            throw new IllegalArgumentException("采购单ID、采购单条目ID、采购单条目明细ID不能为空");
        }
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("采购数量不能小于等于0");
        }
        var fulfillment = new MaterialFulfillment();
        fulfillment.setType(MaterialFulfillmentType.PURCHASE);
        fulfillment.setPurchaseOrderId(purchaseOrderId);
        fulfillment.setPurchaseItemId(purchaseOrderItemId);
        fulfillment.setPurchaseDetailId(purchaseOrderDetailId);
        fulfillment.setQty(quantity);
        return fulfillment;
    }

    public static MaterialFulfillment transfer(Long transferOrderId, BigDecimal quantity) {
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("调拨数量不能小于等于0");
        }
        var fulfillment = new MaterialFulfillment();
        fulfillment.setType(MaterialFulfillmentType.TRANSFER);
        fulfillment.setTransferOrderId(transferOrderId);
        fulfillment.setQty(quantity);
        return fulfillment;
    }

}

