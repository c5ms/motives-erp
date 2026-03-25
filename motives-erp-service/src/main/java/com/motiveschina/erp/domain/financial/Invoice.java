package com.motiveschina.erp.domain.financial;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.BatchSize;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "invoice")
@Getter
@Setter
@FieldNameConstants
public class Invoice extends AbstractDomainRoot {

    // 发票编号
    @Column(name = "invoice_no", length = 20)
    private String invoiceNo;

    // 发票日期
    @Column(name = "invoice_date")
    private LocalDate invoiceDate;

    // 购买方名称
    @Column(name = "buy_name", length = 100)
    private String buyName;

    // 购买方编号（税号/统一社会信用代码）
    @Column(name = "buy_no", length = 100)
    private String buyNo;

    // 销售方名称
    @Column(name = "sell_name", length = 100)
    private String sellName;

    // 销售方编号（税号/统一社会信用代码）
    @Column(name = "sell_no", length = 100)
    private String sellNo;

    // 金额（不含税）
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    // 税额
    @Column(name = "tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tax = BigDecimal.ZERO;

    // 价税合计
    @Column(name = "total_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalPrice = BigDecimal.ZERO;

    //发票总余量
    @Column(name = "surplus_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal surplusAmount;

    // 备注
    @Column(name = "remarks", length = 500)
    private String remarks;

    // 文件名
    @Column(name = "file_name", length = 500)
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 32)
    private List<InvoiceItem> items = Lists.newArrayList();

}
