package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.domain.purchase.MaterialPurchaseFee;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class SettlementFee {


    /**
     * 合同金额(包含合同其他费用)
     */
    @Column(name = "contract_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractAmount = BigDecimal.ZERO;

    //todo 总费用，在来一个结算金额

    /**
     * 总金额（创建结算单时汇算，包含其他费用，扣减）
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 结算金额（创建结算单时汇算，包含其他费用，扣减）,汇总结算单的情况
     */
    @Column(name = "settlement_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementAmount = BigDecimal.ZERO;

    //todo 扣补金额,需要拆分俩字段,并且生成 结算单时 要考虑 扣补金额需要有明细list结算多少钱，其他费用多少钱，需要汇总
    /**
     * 扣款金额 汇总所有order
     */
    @Column(name = "deduction_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal deductionAmount = BigDecimal.ZERO;

    /**
     * 补款金额 汇总所有order
     */
    @Column(name = "addition_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal additionAmount = BigDecimal.ZERO;

    /**
     * 应付金额  第一次合同金额（包含合同其他费用）,没有应付概念，合同的总费用应该就是应付，不要了
     */
    @Column(name = "payable_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal payableAmount = BigDecimal.ZERO;

    /**
     * 已付金额 已付就是真实支付的
     */
    @Column(name = "paid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * 未付金额  未付也不准 是否不显示？
     */
    @Column(name = "unpaid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unpaidAmount = BigDecimal.ZERO;

    /**
     * 结算中金额
     */
    @Column(name = "pending_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingAmount = BigDecimal.ZERO;

    public static SettlementFee empty() {
        return new SettlementFee();
    }

}
