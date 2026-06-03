package com.motiveschina.erp.domain.purchase.schedule;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ContractAmount;
import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequest;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.domain.sys.user.PurchasePosition;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 物料采购进度实体。
 * 记录物料采购的进度信息，包括采购数量、合同关联、出运状态等。
 */
@Entity
@Table(name = "purchase_schedule")
@Getter
@Setter
@FieldNameConstants
public class PurchaseSchedule extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaterialRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_material_id")
    private BulkMaterial bulkMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_request_id")
    private PurchaseRequest purchaseRequest;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private PurchasePurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_price_id")
    private MaterialPrice materialPrice;

    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    @Column(name = "purchase_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQuantity = BigDecimal.ZERO;

    @Column(name = "effective_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal effectiveQty = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_entry_id")
    private PurchaseOrderEntry purchaseOrderEntry;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PurchaseScheduleStatus status = PurchaseScheduleStatus.CONTRACT_PENDING;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @Embedded
    private ContractAmount contractAmount = ContractAmount.empty();

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 采购岗位（冗余字段，用于查询）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    private PurchasePosition purchasePosition;

    public void clearContract() {
        this.purchaseOrder = null;
        this.purchaseOrderEntry = null;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.material != null) {
            this.supplier = material.getSupplier();
            this.isCustomerSpecified = this.request != null ? this.request.getIsCustomerSpecified() : material.getIsCustomerSpecified();
            this.effectiveQty = NumberUtil.mul(this.purchaseQuantity, this.material.getConversionRate());
        }

        if (this.materialPrice != null) {
            this.unitPrice = this.materialPrice.getPrice();
            this.currency = this.materialPrice.getCurrency();
        }

        this.purchaseAmount = NumberUtil.mul(this.unitPrice, this.purchaseQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);

        this.status = PurchaseScheduleStatus.CONTRACT_PENDING;
        this.contractAmount = ContractAmount.empty();

        if (null != this.purchaseOrder) {
            var taxRate = this.getPurchaseOrder().getTaxRate();
            var totalAmountWithTax = this.purchaseAmount;
            var contractAmount = ContractAmount.create(totalAmountWithTax, taxRate);
            var scheduleStatus = switch (this.purchaseOrder.getStatus()) {
                case DRAFT, REVOKED, REVIEWING, REFUSED -> PurchaseScheduleStatus.CONTRACT_DRAFT;
                case EFFECTIVE -> PurchaseScheduleStatus.CONTRACT_EFFECTIVE;
                case INVALID -> PurchaseScheduleStatus.CONTRACT_DRAFT;
            };

            this.setContractAmount(contractAmount);
            this.setStatus(scheduleStatus);
        }
    }
}
