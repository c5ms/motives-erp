package com.motiveschina.erp.domain.material.receive;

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
@Table(name = "material_purchase_return_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseReturnItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_return_id")
    private MaterialPurchaseReturn materialPurchaseReturn;

    @Column(name = "receipt_item_id")
    private Long receiptItemId;

    // todo 改成 purchaseScheduleId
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

    @Column(name = "return_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal returnQty = BigDecimal.ZERO;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    public static MaterialPurchaseReturnItem create(MaterialPurchaseReturn materialPurchaseReturn, MaterialPurchaseReceiptItem receiptItem, BigDecimal returnQty) {
        var item = new MaterialPurchaseReturnItem();
        item.materialPurchaseReturn = materialPurchaseReturn;
        item.receiptItemId = receiptItem.getId();
        item.purchaseId = receiptItem.getPurchaseId();
        item.material = receiptItem.getMaterial();
        item.supplier = receiptItem.getSupplier();
        item.receiveFactory = receiptItem.getReceiveFactory();
        item.returnQty = returnQty;
        item.bulkOrderId = receiptItem.getBulkOrderId();
        item.bulkMaterialId = receiptItem.getBulkMaterialId();
        item.purchaseOrderId = receiptItem.getPurchaseOrderId();
        item.receiveFactory = receiptItem.getReceiveFactory();
        return item;
    }
}
