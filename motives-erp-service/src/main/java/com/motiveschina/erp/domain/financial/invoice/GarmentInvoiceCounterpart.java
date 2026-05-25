package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 成衣发票对开记录
 * <p>
 * 用于国内工厂加工走货场景下，外贸企业与工厂之间的发票对开管理：
 * - 工厂开成衣发票给外贸企业（物料 + 加工费 = 成衣）
 * - 外贸企业开物料发票给工厂（用于工厂的进项抵扣）
 * - 一个出货单只能有一条对开记录
 * </p>
 */
@Entity
@Table(name = "garment_invoice_counterpart")
@Getter
@Setter
@FieldNameConstants
public class GarmentInvoiceCounterpart extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private BulkShipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outbound_factory_id")
    private Factory outboundFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private GarmentInvoiceCounterpartStatus status = GarmentInvoiceCounterpartStatus.DRAFT;

    @Column(name = "material_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialTotalAmount = BigDecimal.ZERO;

    @Column(name = "processing_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingAmount = BigDecimal.ZERO;

    @Column(name = "counterpart_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal counterpartAmount = BigDecimal.ZERO;

    @Column(name = "counterpart_date")
    private LocalDate counterpartDate;

    @Column(name = "operator", length = 100)
    private String operator;

    @Column(name = "remark", length = 500)
    private String remark;

    @OneToMany(mappedBy = "counterpart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GarmentInvoiceCounterpartItem> items = new ArrayList<>();

    public void addItem(GarmentInvoiceCounterpartItem item) {
        item.setCounterpart(this);
        this.items.add(item);
    }

    // 公式：物料总金额 = Σ明细.对开金额
    // 公式：对开总金额 = 物料对开金额 + 加工费
    public void calculateTotals() {
        this.materialTotalAmount = items.stream()
            .map(GarmentInvoiceCounterpartItem::getCounterpartAmount)
            .filter(amount -> amount != null)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.counterpartAmount = materialTotalAmount.add(
            this.processingAmount != null ? this.processingAmount : BigDecimal.ZERO
        );
    }

    // 规则：全部对开时，对开金额 = 单价 × 数量
    public void markAllCounterparted() {
        for (var item : items) {
            if (item.getUnitPrice() != null && item.getQty() != null) {
                item.setCounterpartAmountWithCalculation(item.getUnitPrice().multiply(item.getQty()));
            }
        }
        calculateTotals();
    }

    // 规则：全部排除时，对开金额 = 0
    public void markAllExcluded() {
        for (var item : items) {
            item.setCounterpartAmountWithCalculation(BigDecimal.ZERO);
        }
        calculateTotals();
    }

    // 规则：只有草稿可提交，提交后状态变为EFFECTIVE，记录操作人和日期
    public void submit(String operatorName) {
        AssertionUtils.must(this.status == GarmentInvoiceCounterpartStatus.DRAFT, "只有草稿可提交");
        this.status = GarmentInvoiceCounterpartStatus.EFFECTIVE;
        this.counterpartDate = LocalDate.now();
        this.operator = operatorName;
    }

    // 规则：只有生效可撤销，撤销后状态变为DRAFT，清除操作人和日期
    public void revoke(String operatorName) {
        AssertionUtils.must(this.status == GarmentInvoiceCounterpartStatus.EFFECTIVE, "只有已生效可撤销");
        this.status = GarmentInvoiceCounterpartStatus.DRAFT;
        this.counterpartDate = null;
        this.operator = null;
    }

    public boolean canEdit() {
        return this.status == GarmentInvoiceCounterpartStatus.DRAFT;
    }

    public boolean canDelete() {
        return this.status == GarmentInvoiceCounterpartStatus.DRAFT;
    }

    public boolean canSubmit() {
        return this.status == GarmentInvoiceCounterpartStatus.DRAFT;
    }

    public boolean canRevoke() {
        return this.status == GarmentInvoiceCounterpartStatus.EFFECTIVE;
    }
}
