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
     * 合同金额
     */
    @Column(name = "contract_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractAmount = BigDecimal.ZERO;

    /**
     * 合同其他费用
     */
    @Column(name = "other_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherAmount = BigDecimal.ZERO;

    /**
     * 应付总金额（初始化合同费用,后需要根据结算实际情况联动）
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 结算金额
     */
    @Column(name = "settlement_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementAmount = BigDecimal.ZERO;

    /**
     * 扣款金额
     */
    @Column(name = "deduction_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal deductionAmount = BigDecimal.ZERO;

    /**
     * 补款金额
     */
    @Column(name = "addition_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal additionAmount = BigDecimal.ZERO;

    /**
     * 已付金额
     */
    @Column(name = "paid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidAmount = BigDecimal.ZERO;


    public static SettlementFee empty() {
        return new SettlementFee();
    }

}
