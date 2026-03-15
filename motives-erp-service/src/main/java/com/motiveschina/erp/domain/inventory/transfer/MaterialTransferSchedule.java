package com.motiveschina.erp.domain.inventory.transfer;

import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "material_transfer_schedule")
@Getter
@Setter
@FieldNameConstants
public class MaterialTransferSchedule extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaterialRequest request;

    /**
     * 调拨物料供应商，可能跟plan不一致。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /**
     * 调拨物料，可能跟plan不一致。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(name = "transfer_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal transferQty = BigDecimal.ZERO;

    @Column(name = "effective_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal effectiveQty = BigDecimal.ZERO;

    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "material_category")
    private MaterialCategory materialCategory;

    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    /** 关联库存v2调拨单 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_transfer_order_id")
    private StockTransferOrder stockTransferOrder;

    /** 库存 v2 ID，调拨来源库存 */
    @Column(name = "stock_id")
    private Long stockId;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_factory_id")
    private Factory originalFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_status", length = 30)
    private MaterialTransferScheduleStatus transferStatus = MaterialTransferScheduleStatus.ORDER_PENDING;

    public static MaterialTransferSchedule create(MaterialRequest plan, BigDecimal unitPrice) {
        var transfer = new MaterialTransferSchedule();
        transfer.request = plan;
        transfer.unitPrice = unitPrice;
        transfer.bulkOrderId = plan.getBulkOrder() != null ? plan.getBulkOrder().getId() : null;
        transfer.bulkMaterialId = plan.getBulkMaterial() != null ? plan.getBulkMaterial().getId() : null;
        transfer.purchaseOrderId = plan.getPurchaseOrder() != null ? plan.getPurchaseOrder().getId() : null;
        transfer.customer = plan.getCustomer();

        transfer.purpose = plan.getPurpose();
        transfer.isCustomerSpecified = Boolean.TRUE.equals(plan.getIsCustomerSpecified());
        return transfer;
    }

    public MaterialTransferSchedule setMaterial(Material material) {
        this.material = material;
        if (material != null) {
            this.supplier = material.getSupplier();
            this.materialCategory = material.getCategory();
            this.currency = material.getPurchaseCurrency();
        }
        this.tidy();
        return this;
    }

    @PreUpdate
    @PrePersist
    public void tidy() {
        if (null != this.transferQty && null != this.material) {
            this.effectiveQty = this.transferQty.multiply(this.material.getConversionRate());
        }

        if (this.unitPrice != null && this.transferQty != null) {
            this.totalAmount = this.unitPrice.multiply(this.transferQty).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            this.totalAmount = BigDecimal.ZERO;
        }
    }

}
