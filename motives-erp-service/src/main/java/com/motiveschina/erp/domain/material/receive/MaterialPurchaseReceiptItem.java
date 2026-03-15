package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_purchase_receipt_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseReceiptItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id")
    private MaterialPurchaseReceipt receipt;

    // todo 改为 purchaseScheduleId
    @Column(name = "purchase_id")
    private Long purchaseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @Column(name = "receive_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receiveQty = BigDecimal.ZERO;

    @Column(name = "returned_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal returnedQty = BigDecimal.ZERO;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "is_final", columnDefinition = "boolean default false")
    private boolean isFinal = true;

    public static MaterialPurchaseReceiptItem create(MaterialPurchaseReceipt receipt, MaterialPurchaseSchedule purchaseSchedule) {
        var item = new MaterialPurchaseReceiptItem();
        item.receipt = receipt;
        item.purchaseId = purchaseSchedule.getId();
        item.material = purchaseSchedule.getMaterial();
        item.supplier = purchaseSchedule.getSupplier();
        item.receiveFactory = purchaseSchedule.getReceiveFactory();
        item.bulkOrderId = purchaseSchedule.getBulkOrder() != null ? purchaseSchedule.getBulkOrder().getId() : null;
        item.bulkMaterialId = purchaseSchedule.getBulkMaterial() != null ? purchaseSchedule.getBulkMaterial().getId() : null;
        item.purchaseOrderId = purchaseSchedule.getPurchaseOrder() != null ? purchaseSchedule.getPurchaseOrder().getId() : null;
        item.setReceiveQty(purchaseSchedule.getPurchaseQuantity().subtract(purchaseSchedule.getReceivedQty()));
        return item;
    }
}
