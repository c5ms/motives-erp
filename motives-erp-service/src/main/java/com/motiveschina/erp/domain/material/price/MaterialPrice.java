package com.motiveschina.erp.domain.material.price;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_price")
@Getter
@Setter
@FieldNameConstants
public class MaterialPrice extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_type", length = 20, nullable = false)
    private MaterialPriceType priceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal price;

    @Column(name = "currency", length = 20, nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private MaterialPriceStatus status = MaterialPriceStatus.DRAFT;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @Column(name = "disabled", columnDefinition = "boolean default false")
    private Boolean disabled = false;

    public void submitReview() {
        AssertionUtils.must(this.status == MaterialPriceStatus.DRAFT, "只有草稿状态可提交审批");
        this.status = MaterialPriceStatus.REVIEWING;
    }

    public void approve() {
        AssertionUtils.must(this.status == MaterialPriceStatus.REVIEWING, "只有审批中状态可审批通过");
        this.status = MaterialPriceStatus.ENABLED;
    }

    public void reject() {
        AssertionUtils.must(this.status == MaterialPriceStatus.REVIEWING, "只有审批中状态可审批拒绝");
        this.status = MaterialPriceStatus.REJECTED;
    }

    public void resubmit() {
        AssertionUtils.must(this.status == MaterialPriceStatus.REJECTED, "只有审批拒绝状态可重新提交");
        this.status = MaterialPriceStatus.DRAFT;
    }

    public void enable() {
        AssertionUtils.must(this.status == MaterialPriceStatus.ENABLED, "只有已生效状态可启用");
        this.disabled = false;
    }

    public void disable() {
        AssertionUtils.must(this.status == MaterialPriceStatus.ENABLED, "只有已生效状态可禁用");
        this.disabled = true;
    }

    public boolean isExclusive() {
        return this.priceType == MaterialPriceType.EXCLUSIVE;
    }

    public boolean isEffective() {
        return this.status == MaterialPriceStatus.ENABLED;
    }
}
