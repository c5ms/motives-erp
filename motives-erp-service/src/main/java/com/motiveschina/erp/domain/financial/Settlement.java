package com.motiveschina.erp.domain.financial;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "settlement")
@Getter
@Setter
@FieldNameConstants
public class Settlement extends AbstractDomainRoot {

    public static final ErrorCode SETTLEMENT_ERROR = SimpleErrorCode.of("SETTLEMENT_ERROR", "结算项生成失败");
    public static final ErrorCode SETTLEMENT_TYPE_ERROR = SimpleErrorCode.of("SETTLEMENT_TYPE_ERROR", "结算项类型有误");

    /**
     * 采购单ID
     */
    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    /**
     * 采购单号
     */
    @Column(name = "purchase_order_no")
    private String purchaseOrderNo;

    /**
     * 采购单合同号
     */
    @Column(name = "purchase_contract_no")
    private String purchaseContractNo;


    /**
     * 生产单ID
     */
    @Column(name = "production_order_id")
    private Long productionOrderId;

    /**
     * 出运单ID
     */
    @Column(name = "delivery_order_id")
    private Long deliveryOrderId;

    /**
     * 结算业务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private SettlementBizType type;

    /**
     * 合同金额(包含合同其他费用)
     */
    @Column(name = "contract_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractAmount = BigDecimal.ZERO;

    /**
     * 结算金额
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    //todo 扣补金额,需要拆分俩字段,并且生成 结算单时 要考虑 扣补金额需要有明细list结算多少钱，其他费用多少钱，需要汇总
    /**
     * 扣补金额
     */
    @Column(name = "deduction_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal deductionAmount = BigDecimal.ZERO;

    /**
     * 补款金额
     */
    @Column(name = "addition_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal additionAmount = BigDecimal.ZERO;

    /**
     * 应付金额
     */
    @Column(name = "payable_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal payableAmount = BigDecimal.ZERO;

    /**
     * 已付金额
     */
    @Column(name = "paid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * 未付金额
     */
    @Column(name = "unpaid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unpaidAmount = BigDecimal.ZERO;

    /**
     * 结算中金额
     */
    @Column(name = "pending_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingAmount = BigDecimal.ZERO;

    /**
     * 结算状态 (整单结算时结算完成)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SettlementStatus status = SettlementStatus.PENDING;

    /**
     * 付款币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 结汇方式（如 电汇TT、信用证LC”）
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;


    /**
     * 主要结算费用明细
     */
    @OneToMany(mappedBy = "settlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementItem> items = Lists.newArrayList();

    /**
     * 结算单列表
     */
    @OneToMany(mappedBy = "settlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettlementOrder> orders = Lists.newArrayList();

  //todo 费用登记功能根据PO绑定，但是不走结算逻辑，单独结算 （漏费用候补可以走费用登记计算），考虑单独一个模块，因为可能有收和支，和结算两个领域
    //todo 考虑费用登记的数据如何存储

}
