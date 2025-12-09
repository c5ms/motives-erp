package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.shared.enums.InventoryType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Embeddable

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryUnit implements ToSku {

    // 库存类型： 成衣，样衣， 物料
    // todo 生产用料，生产余料？
    @Column(name = "unit_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryType type;

    // 如果是成衣、样衣，则记录款式id
    @Column(name = "unit_style_id")
    private Long styleId;

    // 如果是物料，则记录物料id
    @Column(name = "unit_material_id")
    private Long materialId;

    // 大货订单 id
    @Column(name = "unit_bulk_order_id")
    private Long bulkOrderId;

    // 采购订单 id
    @Column(name = "unit_purchase_order_id")
    private Long purchaseOrderId;

    // 供应商 id
    @Column(name = "unit_supplier_id")
    private Long supplierId;

    // 单件价值
    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    @Builder
    public InventoryUnit(InventoryType type,
                         Long styleId,
                         Long materialId,
                         Long bulkOrderId,
                         Long purchaseOrderId,
                         Long supplierId,
                         BigDecimal unitPrice) {
        this.type = type;
        this.styleId = styleId;
        this.materialId = materialId;
        this.bulkOrderId = bulkOrderId;
        this.purchaseOrderId = purchaseOrderId;
        this.supplierId = supplierId;
        this.unitPrice = unitPrice;
    }

    /**
     * 大货生产所需物料
     *
     * @param materialId      物料
     * @param unitPrice  单价
     * @param bulkOrderId     大货订单
     * @param supplierId      供应商
     * @param purchaseOrderId 采购订单
     * @return 物料库存品
     */
    public static InventoryUnit materialForBulkOrder(Long materialId,
                                                     BigDecimal unitPrice,
                                                        Long bulkOrderId,
                                                        Long supplierId,
                                                        Long purchaseOrderId) {
        return InventoryUnit.builder()
            .type(InventoryType.MATERIAL)
            .bulkOrderId(bulkOrderId)
            .unitPrice(unitPrice)
            .purchaseOrderId(purchaseOrderId)
            .supplierId(supplierId)
            .materialId(materialId)
            .build();
    }

    public BigDecimal totalPriceOf(InventoryQty qty){
        return this.unitPrice.multiply(qty.getTotalQty());
    }


    public String toSku() {
        return String.format("%s_%s_%s_%s_%s",
            type,
            styleId,
            bulkOrderId,
            purchaseOrderId,
            supplierId);
    }

}
