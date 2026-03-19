package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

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

    /** 记账数量：实际跟供应商结算的数量 */
    @Column(name = "book_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal bookQty = BigDecimal.ZERO;

    /** 入账数量：记账数量中已走货并分摊到成本的数量 */
    @Column(name = "posted_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal postedQty = BigDecimal.ZERO;

    /** 合同单价（收料时从采购计划快照，用于计算成本单价） */
    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice = BigDecimal.ZERO;

    /** 成本单价 = (记账数量 × 合同单价) / 入库数量（收料数量），永不为 null，未计算时为 ZERO */
    @Column(name = "cost_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costPrice = BigDecimal.ZERO;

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
        item.setBookQty(item.getReceiveQty());
        item.setContractUnitPrice(purchaseSchedule.getUnitPrice() != null ? purchaseSchedule.getUnitPrice() : BigDecimal.ZERO);
        item.tidy();
        return item;
    }

    /** 整理并计算派生字段，保存前可手动调用以立即看到结果 */
    @PrePersist
    @PreUpdate
    public void tidy() {
        if (receiveQty == null || receiveQty.compareTo(BigDecimal.ZERO) <= 0
            || bookQty == null || contractUnitPrice == null) {
            this.costPrice = BigDecimal.ZERO;
            return;
        }
        this.costPrice = bookQty.multiply(contractUnitPrice)
            .divide(receiveQty, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
