package com.motiveschina.erp.domain.plan.material;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "material_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialSchedule extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MaterialPlan plan;

    /**
     * 实采物料供应商，可能跟plan不一致。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    /**
     * 实采物料，可能跟plan不一致。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Column(name = "bulk_material_id", nullable = false)
    private Long bulkMaterialId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal scheduleQty = BigDecimal.ZERO;

    @Column(name = "effective_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal effectiveQty = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "material_color")
    private String materialColor;

    @Column(name = "material_size")
    private String materialSize;

    @Column(name = "material_category")
    private MaterialCategory materialCategory;

    @Column(name = "material_source")
    private MaterialSource materialSource;

    @Column(name = "contract_id")
    private Long contractId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MaterialScheduleStatus status = MaterialScheduleStatus.CONTRACT_PENDING;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private MaterialPlanPurpose purpose;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    // todo 目前系统无法判定用户是否超采
    @Column(name = "is_overflow")
    private boolean isOverflow = false;

    public static MaterialSchedule create(MaterialPlan plan, LocalDate deliveryDate) {
        var schedule = new MaterialSchedule();
        schedule.plan = plan;
        schedule.bulkOrderId = plan.getBulkOrderId();
        schedule.bulkMaterialId = plan.getBulkMaterialId();
        schedule.customer = plan.getCustomer();
        schedule.styleNo = plan.getStyleNo();
        schedule.deliveryDate = deliveryDate;
        schedule.purpose = plan.getPurpose();
        return schedule;
    }

    public MaterialSchedule setMaterial(Material material) {
        this.material = material;
        this.supplier = material.getSupplier();
        this.materialCategory = material.getCategory();
        this.materialSource = material.getSource();
        this.currency = material.getPurchaseCurrency();
        this.unitPrice = material.getPurchasePrice();
        this.tidy();
        return this;
    }

    public MaterialSchedule setScheduleQty(BigDecimal quantity) {
        this.scheduleQty = quantity != null ? quantity : BigDecimal.ZERO;
        this.tidy();
        return this;
    }

    public MaterialSchedule setCurrency(String currency) {
        this.currency = currency;
        this.tidy();
        return this;
    }

    public MaterialSchedule setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.tidy();
        return this;
    }

    public MaterialSchedule setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public MaterialSchedule setReceiveFactory(Factory receiveFactory) {
        this.receiveFactory = receiveFactory;
        return this;
    }

    public void signupContract(Long contractId) {
        this.contractId = contractId;
    }

    public void releaseContract() {
        this.contractId = null;
        this.status = MaterialScheduleStatus.CONTRACT_PENDING;
    }

    public MaterialSchedule setStatus(MaterialScheduleStatus status) {
        this.status = status != null ? status : MaterialScheduleStatus.CONTRACT_PENDING;
        return this;
    }

    private void tidy() {
        if (null != this.scheduleQty && null != this.material) {
            this.effectiveQty = this.scheduleQty.multiply(this.material.getConversionRate());
        }

        if (this.unitPrice != null && this.scheduleQty != null) {
            this.totalAmount = this.unitPrice.multiply(this.scheduleQty).setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
        } else {
            this.totalAmount = BigDecimal.ZERO;
        }

    }

}
