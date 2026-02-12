package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialPrice;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "material_purchase")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPurchase extends AbstractDomainRoot {

    public static final ErrorCode MATERIAL_SCHEDULE_ERROR = SimpleErrorCode.of("MATERIAL_SCHEDULE_ERROR", "此物料对应计划不存在");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaterialRequest request;

    /**
     * 实采物料供应商，可能跟plan不一致。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /**
     * 实采物料，可能跟plan不一致。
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_price_id")
    private MaterialPrice materialPrice;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(name = "schedule_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal scheduleQty = BigDecimal.ZERO;

    @Column(name = "effective_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal effectiveQty = BigDecimal.ZERO;

    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category")
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_source")
    private MaterialSource materialSource;

    @Column(name = "contract_id")
    private Long contractId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MaterialPurchaseStatus status = MaterialPurchaseStatus.CONTRACT_PENDING;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    public static MaterialPurchase create(MaterialRequest plan, LocalDate deliveryDate) {
        var purchase = new MaterialPurchase();
        purchase.request = plan;
        purchase.bulkOrderId = plan.getBulkOrderId();
        purchase.bulkMaterialId = plan.getBulkMaterialId();
        purchase.preparationId = plan.getPreparationId();
        purchase.customer = plan.getCustomer();
        purchase.styleNo = plan.getStyleNo();
        purchase.deliveryDate = deliveryDate;
        purchase.purpose = plan.getPurpose();
        return purchase;
    }

    public MaterialPurchase setMaterial(Material material, MaterialPrice price) {
        this.material = material;
        this.materialPrice = price;
        this.unitPrice = price != null ? price.getPrice() : BigDecimal.ZERO;
        this.supplier = material.getSupplier();
        this.materialCategory = material.getCategory();
        this.materialSource = material.getSource();
        this.currency = material.getPurchaseCurrency();
        this.tidy();
        return this;
    }

    public MaterialPurchase setScheduleQty(BigDecimal quantity) {
        this.scheduleQty = quantity != null ? quantity : BigDecimal.ZERO;
        this.tidy();
        return this;
    }

    public MaterialPurchase setReceivedQty(BigDecimal receivedQty) {
        this.receivedQty = receivedQty != null ? receivedQty : BigDecimal.ZERO;
        return this;
    }

    public MaterialPurchase setCurrency(String currency) {
        this.currency = currency;
        this.tidy();
        return this;
    }

    public MaterialPurchase setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.tidy();
        return this;
    }

    public MaterialPurchase setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public MaterialPurchase setReceiveFactory(Factory receiveFactory) {
        this.receiveFactory = receiveFactory;
        return this;
    }

    public void signupContract(Long contractId) {
        this.contractId = contractId;
    }

    public void releaseContract() {
        this.contractId = null;
        this.status = MaterialPurchaseStatus.CONTRACT_PENDING;
    }

    public MaterialPurchase setStatus(MaterialPurchaseStatus status) {
        this.status = status != null ? status : MaterialPurchaseStatus.CONTRACT_PENDING;
        return this;
    }

    public void updateReceivedQty(java.math.BigDecimal receivedQty) {
        this.receivedQty = receivedQty != null ? receivedQty : BigDecimal.ZERO;
    }

    private void tidy() {
        if (null != this.scheduleQty && null != this.material) {
            this.effectiveQty = this.scheduleQty.multiply(this.material.getConversionRate());
        }

        if (this.unitPrice != null && this.scheduleQty != null) {
            this.totalAmount = this.unitPrice.multiply(this.scheduleQty).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            this.totalAmount = BigDecimal.ZERO;
        }

    }

}
