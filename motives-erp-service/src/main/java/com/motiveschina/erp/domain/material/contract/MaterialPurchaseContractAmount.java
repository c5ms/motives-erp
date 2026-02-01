package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class MaterialPurchaseContractAmount {

    /**
     * 含税总金额
     */
    @Column(name = "total_amount_with_tax",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmountWithTax = BigDecimal.ZERO;

    /**
     * 不含税总金额
     */
    @Column(name = "total_amount",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 税额
     */
    @Column(name = "tax_amount",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    public static MaterialPurchaseContractAmount empty() {
        return new MaterialPurchaseContractAmount();
    }

    public static MaterialPurchaseContractAmount create(BigDecimal totalAmountWithTax, BigDecimal taxRate){
        MaterialPurchaseContractAmount amount = new MaterialPurchaseContractAmount();
        amount.totalAmountWithTax = totalAmountWithTax;
        if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            amount.totalAmount = totalAmountWithTax.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            amount.taxAmount = totalAmountWithTax.subtract(amount.totalAmount);
        } else {
            amount.totalAmount = totalAmountWithTax;
            amount.taxAmount = BigDecimal.ZERO;
        }
        return amount;
    }

}
