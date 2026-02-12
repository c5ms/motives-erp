package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "production_material_receipt_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionMaterialReceiptItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id")
    private ProductionMaterialReceipt receipt;

    @Column(name = "purchase_id")
    private Long purchaseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "receive_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receiveQty = BigDecimal.ZERO;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "remark", length = 500)
    private String remark;

    public static ProductionMaterialReceiptItem create(ProductionMaterialReceipt receipt, MaterialPurchase purchase) {
        var item = new ProductionMaterialReceiptItem();
        item.receipt = receipt;
        item.purchaseId = purchase.getId();
        item.material = purchase.getMaterial();
        item.supplier = purchase.getSupplier();
        var scheduleQty = purchase.getScheduleQty() != null ? purchase.getScheduleQty() : BigDecimal.ZERO;
        var rate = purchase.getMaterial() != null && purchase.getMaterial().getConversionRate() != null
            ? purchase.getMaterial().getConversionRate()
            : BigDecimal.ONE;
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            rate = BigDecimal.ONE;
        }
        item.receiveQty = scheduleQty.multiply(rate);
        item.bulkOrderId = purchase.getBulkOrderId();
        item.bulkMaterialId = purchase.getBulkMaterialId();
        return item;
    }

    public ProductionMaterialReceiptItem setReceiveQty(BigDecimal receiveQty) {
        this.receiveQty = receiveQty != null ? receiveQty : BigDecimal.ZERO;
        return this;
    }

    public ProductionMaterialReceiptItem setRemark(String remark) {
        this.remark = remark;
        return this;
    }

}
