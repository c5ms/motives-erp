package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "purchase_sample_detail")
@Getter
@Setter
@FieldNameConstants
public class PurchaseSampleDetail extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id")
    private PurchaseSampleApplication application;

    @Column(name = "dev_requirement", length = 200)
    private String devRequirement;

    @Column(name = "style_no", length = 50)
    private String styleNo;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "sample_piece_count")
    private Integer samplePieceCount;

    @Column(name = "sample_consumption", precision = 10, scale = 4)
    private BigDecimal sampleConsumption;

    @Column(name = "consumption_unit", length = 20)
    private String consumptionUnit;

    @Column(name = "demand_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQuantity;

    @Column(name = "application_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal applicationQuantity;

    @Column(name = "category", length = 20)
    private ApplicationCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "material_no", length = 50)
    private String materialNo;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_method", length = 20)
    private SettlementMethod settlementMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_type", length = 20)
    private InvoiceType invoiceType;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "bulk_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal bulkUnitPrice;

    @Column(name = "sample_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleUnitPrice;

    @Column(name = "sample_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleFee;

    @Column(name = "small_batch_machine_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal smallBatchMachineFee;

    @Column(name = "dyeing_small_vat_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal dyeingSmallVatFee;

    @Column(name = "pattern_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal patternFee;

    @Column(name = "other_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherFee;

    @Column(name = "other_fee_description", length = 200)
    private String otherFeeDescription;

    @Column(name = "sample_fee_total", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleFeeTotal;

    @Column(name = "sample_fee_application_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal sampleFeeApplicationAmount;

    @Column(name = "saved_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal savedAmount;

    @Column(name = "remark", length = 500)
    private String remark;

    public void calculate() {
        // 公式：需求数量 = 样衣数量 × 样品单耗
        if (samplePieceCount != null && sampleConsumption != null) {
            this.demandQuantity = BigDecimal.valueOf(samplePieceCount).multiply(sampleConsumption);
        }
        
        // 公式：样品费 = 样品单价 × 申请数量
        if (sampleUnitPrice != null && applicationQuantity != null) {
            this.sampleFee = sampleUnitPrice.multiply(applicationQuantity);
        }
        
        // 公式：样品费总计 = 样品费 + 小批量上机费 + 染色小缸费 + 版费 + 其它费用
        BigDecimal total = BigDecimal.ZERO;
        total = total.add(sampleFee != null ? sampleFee : BigDecimal.ZERO);
        total = total.add(smallBatchMachineFee != null ? smallBatchMachineFee : BigDecimal.ZERO);
        total = total.add(dyeingSmallVatFee != null ? dyeingSmallVatFee : BigDecimal.ZERO);
        total = total.add(patternFee != null ? patternFee : BigDecimal.ZERO);
        total = total.add(otherFee != null ? otherFee : BigDecimal.ZERO);
        this.sampleFeeTotal = total;

        // 公式：样品费申请总额 = 样品费总计 - 减免金额
        BigDecimal saved = savedAmount != null ? savedAmount : BigDecimal.ZERO;
        this.sampleFeeApplicationAmount = total.subtract(saved).max(BigDecimal.ZERO);
    }
}