package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "bulk_shipment_company_cost")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCompanyCost extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private BulkShipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "company_name", length = 100)
    private String companyName;

    @Column(name = "is_overseas")
    private Boolean isOverseas;

    @Enumerated(EnumType.STRING)
    @Column(name = "cost_type", length = 20)
    private CostType costType;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountUsd = BigDecimal.ZERO;

    @Column(name = "amount_rmb_without_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountRmbWithoutTax = BigDecimal.ZERO;

    @Column(name = "amount_rmb_with_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountRmbWithTax = BigDecimal.ZERO;

    @Column(name = "currency", length = 10)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type_cate", length = 20)
    private FeeTypeCate feeTypeCate;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType;

    // 买方公司ID，从订舱获取
    @Column(name = "buyer_id")
    private Long buyerId;

    // 买方公司名称（冗余存储）
    @Column(name = "buyer_name", length = 100)
    private String buyerName;

    // 公式：报关金额(USD) = 报关单价 × 数量
    @Column(name = "customs_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsAmount = BigDecimal.ZERO;

    // 公式：利润金额(USD) = 报关金额 - 成本金额
    @Column(name = "profit_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal profitAmount = BigDecimal.ZERO;

    // 公式：利润率(%) = 利润金额 ÷ 报关金额 × 100
    @Column(name = "profit_rate", precision = 5, scale = 2)
    private BigDecimal profitRate = BigDecimal.ZERO;

    public enum CostType {
        FABRIC,
        ACCESSORY,
        PROCESSING,
        SHIPPING
    }
}