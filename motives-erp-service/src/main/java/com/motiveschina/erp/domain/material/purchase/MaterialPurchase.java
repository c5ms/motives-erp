package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialSource;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "material_purchase")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchase extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaterialRequest request;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 客户款号
    @Column(name = "style_no")
    private String styleNo;

    // 物料供方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 关联大货订单
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 关联大货物料
    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    // 关联采购单
    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    // 采购物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category")
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_source")
    private MaterialSource materialSource;

    @Column(name = "schedule_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal scheduleQty = BigDecimal.ZERO;

    @Column(name = "effective_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal effectiveQty = BigDecimal.ZERO;

    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    @Column(name = "returned_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal returnedQty = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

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

    @Column(name = "is_received", columnDefinition = "boolean default false")
    private boolean isReceived = false;

    public static MaterialPurchase create(MaterialRequest plan, LocalDate deliveryDate) {
        var purchase = new MaterialPurchase();
        purchase.request = plan;
        purchase.bulkOrderId = plan.getBulkOrderId();
        purchase.bulkMaterialId = plan.getBulkMaterialId();
        purchase.purchaseOrderId = plan.getPurchaseOrderId();
        purchase.customer = plan.getCustomer();
        purchase.styleNo = plan.getStyleNo();
        purchase.deliveryDate = deliveryDate;
        purchase.purpose = plan.getPurpose();
        return purchase;
    }

    public String getCurrency() {
        return material != null ? material.getPurchaseCurrency() : null;
    }

    public BigDecimal getUnitPrice() {
        return material != null && material.getPrice() != null ? material.getPrice() : BigDecimal.ZERO;
    }

    public MaterialPurchase setMaterial(Material material) {
        this.material = material;
        this.supplier = material.getSupplier();
        this.materialCategory = material.getCategory();
        this.materialSource = material.getSource();
        this.tidy();
        return this;
    }

    public MaterialPurchase setScheduleQty(BigDecimal quantity) {
        this.scheduleQty = quantity != null ? quantity : BigDecimal.ZERO;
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


    private void tidy() {
        if (null != this.scheduleQty && null != this.material) {
            this.effectiveQty = this.scheduleQty.multiply(this.material.getConversionRate());
        }
        var unitPrice = getUnitPrice();
        if (unitPrice != null && this.scheduleQty != null) {
            this.totalAmount = unitPrice.multiply(this.scheduleQty).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            this.totalAmount = BigDecimal.ZERO;
        }
    }

}
