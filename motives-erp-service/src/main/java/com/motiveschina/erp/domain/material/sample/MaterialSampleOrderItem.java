package com.motiveschina.erp.domain.material.sample;

import cn.hutool.core.util.ObjectUtil;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.InvoiceType;
import com.motiveschina.erp.domain.shared.model.SettlementMethod;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "material_sample_order_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialSampleOrderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private MaterialSampleOrder order;

    @Column(name = "dev_requirement", length = 1000)
    private String devRequirement;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "sample_qty")
    private Integer sampleQty;

    @Column(name = "unit_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitConsumption;

    @Column(name = "use_unit", length = 20)
    private String useUnit;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty;

    @Column(name = "apply_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal applyQty;

    @Column(name = "sample_category", length = 50)
    private String sampleCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "material_code", length = 100)
    private String materialCode;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_method", length = 20)
    private SettlementMethod settlementMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_type", length = 20)
    private InvoiceType invoiceType;

    @Column(name = "currency", length = 50)
    private String currency;

    @Column(name = "bulk_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal bulkUnitPrice;

    @Column(name = "sample_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleUnitPrice;

    @Column(name = "sample_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleFee;

    @Column(name = "pilot_run_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pilotRunFee;

    @Column(name = "plate_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal plateFee;

    @Column(name = "other_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherFee;

    @Column(name = "saved_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal savedAmount;

    @Column(name = "sample_fee_total", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleFeeTotal;

    @Column(name = "sample_fee_apply_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleFeeApplyAmount;

    @Column(name = "remark", length = 500)
    private String remark;

    public void tidy() {
        if (unitConsumption != null && sampleQty != null) {
            this.demandQty = unitConsumption.multiply(BigDecimal.valueOf(sampleQty))
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        if (sampleUnitPrice != null && applyQty != null) {
            this.sampleFee = sampleUnitPrice.multiply(applyQty).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        var sample = ObjectUtil.defaultIfNull(sampleFee, BigDecimal.ZERO);
        var pilot = ObjectUtil.defaultIfNull(pilotRunFee, BigDecimal.ZERO);
        var plate = ObjectUtil.defaultIfNull(plateFee, BigDecimal.ZERO);
        var other = ObjectUtil.defaultIfNull(otherFee, BigDecimal.ZERO);
        this.sampleFeeTotal = sample.add(pilot).add(plate).add(other).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        var saved = ObjectUtil.defaultIfNull(savedAmount, BigDecimal.ZERO);
        this.sampleFeeApplyAmount = this.sampleFeeTotal.subtract(saved).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

}
