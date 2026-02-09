package com.motiveschina.erp.domain.material.transfer;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "material_transfer")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialTransfer extends AbstractDomainRoot {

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

    @Column(name = "preparation_id")
    private Long preparationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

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

    @Column(name = "material_source")
    private MaterialSource materialSource;

    @Column(name = "inventory_transfer_order_id")
    private Long inventoryTransferOrderId;

    @Column(name = "inventory_id")
    private Long inventoryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_factory_id")
    private Factory originalFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @Column(name = "remark", length = 500)
    private String remark;

    public static MaterialTransfer create(MaterialRequest plan, BigDecimal unitPrice , LocalDate deliveryDate) {
        var transfer = new MaterialTransfer();
        transfer.request = plan;
        transfer.unitPrice = unitPrice;
        transfer.bulkOrderId = plan.getBulkOrderId();
        transfer.bulkMaterialId = plan.getBulkMaterialId();
        transfer.preparationId = plan.getPreparationId();
        transfer.customer = plan.getCustomer();
        transfer.styleNo = plan.getStyleNo();
        transfer.deliveryDate = deliveryDate;
        transfer.purpose = plan.getPurpose();
        return transfer;
    }

    public MaterialTransfer setMaterial(Material material) {
        this.material = material;
        if (material != null) {
            this.supplier = material.getSupplier();
            this.materialCategory = material.getCategory();
            this.materialSource = material.getSource();
            this.currency = material.getPurchaseCurrency();
        }
        this.tidy();
        return this;
    }

    public MaterialTransfer setTransferQty(BigDecimal quantity) {
        this.transferQty = quantity != null ? quantity : BigDecimal.ZERO;
        this.tidy();
        return this;
    }

    public MaterialTransfer setReceivedQty(BigDecimal receivedQty) {
        this.receivedQty = receivedQty != null ? receivedQty : BigDecimal.ZERO;
        return this;
    }

    public MaterialTransfer setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public MaterialTransfer setReceiveFactory(Factory receiveFactory) {
        this.receiveFactory = receiveFactory;
        return this;
    }

    public MaterialTransfer setOriginalFactory(Factory originalFactory) {
        this.originalFactory = originalFactory;
        return this;
    }

    public MaterialTransfer setInventoryTransferOrderId(Long inventoryTransferOrderId) {
        this.inventoryTransferOrderId = inventoryTransferOrderId;
        return this;
    }
    public MaterialTransfer setInventoryId(Long inventoryId) {
        this.inventoryId = inventoryId;
        return this;
    }


    private void tidy() {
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
