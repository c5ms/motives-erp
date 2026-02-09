package com.motiveschina.erp.domain.financial;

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
public class SettlementRequestOrderFee {


    /**
     * 总费用
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 物料费用
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 其他费用
     */
    @Column(name = "other_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherAmount = BigDecimal.ZERO;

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


    public static SettlementRequestOrderFee empty() {
        return new SettlementRequestOrderFee();
    }

}
