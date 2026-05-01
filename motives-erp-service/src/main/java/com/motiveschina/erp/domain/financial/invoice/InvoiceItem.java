package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "invoice_item")
@Getter
@Setter
@FieldNameConstants
public class InvoiceItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    // 商品/服务名称
    @Column(name = "name", length = 500)
    private String name;

    // 规格型号
    @Column(name = "size", length = 500)
    private String size;

    // 单位
    @Column(name = "unit", length = 10)
    private String unit;

    // 数量
    @Column(name = "number", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal number = BigDecimal.ZERO;

    // 单价
    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = 13)
    private BigDecimal price = BigDecimal.ZERO;

    // 金额（不含税）
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    // 税率(%)
    @Column(name = "rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal rate = BigDecimal.ZERO;

    // 税额
    @Column(name = "tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tax = BigDecimal.ZERO;

    //发票项目数量余量
    @Column(name = "surplus_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal surplusQty;

    //发票金额余量
    @Column(name = "surplus_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal surplusAmount;


}
