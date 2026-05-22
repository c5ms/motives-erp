package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "bulk_quotation")
@Getter
@Setter
@FieldNameConstants
public class BulkQuotation extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Column(name = "season", length = 50)
    private String season;

    @Column(name = "product_name", length = 100)
    private String productName;

    @Column(name = "attachment", length = 500)
    private String attachment;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "quotation_round")
    private Integer quotationRound;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkQuotationStatus status = BulkQuotationStatus.DRAFT;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "qty")
    private Integer qty;

    @Column(name = "unit_cost", precision = 20, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "unit_price", precision = 20, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "gp", precision = 20, scale = 2)
    private BigDecimal gp;

    @Column(name = "currency", length = 50)
    private String currency;

    @Column(name = "is_return")
    private Boolean isReturn = false;

    @Column(name = "incoterms", length = 50)
    private String incoterms;

    public void review() {
        AssertionUtils.must(this.status == BulkQuotationStatus.DRAFT, "报价单状态无效");
        this.status = BulkQuotationStatus.REVIEW;
    }

    public void effective() {
        AssertionUtils.must(this.status == BulkQuotationStatus.REVIEW, "报价单状态无效");
        this.status = BulkQuotationStatus.EFFECTIVE;
    }

    public void refuse() {
        AssertionUtils.must(this.status == BulkQuotationStatus.REVIEW, "报价单状态无效");
        this.status = BulkQuotationStatus.REFUSE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == BulkQuotationStatus.EFFECTIVE, "报价单状态无效");
        this.status = BulkQuotationStatus.REVOKED;
    }

    public void submit() {
        AssertionUtils.must(this.status == BulkQuotationStatus.DRAFT, "报价单状态无效");
        this.status = BulkQuotationStatus.EFFECTIVE;
    }

    public void calculateGp() {
        if (unitPrice != null && unitCost != null && unitPrice.compareTo(BigDecimal.ZERO) > 0) {
            gp = unitPrice.subtract(unitCost).divide(unitPrice, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        } else {
            gp = BigDecimal.ZERO;
        }
    }
}
