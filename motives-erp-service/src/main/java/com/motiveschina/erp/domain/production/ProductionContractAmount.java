package com.motiveschina.erp.domain.production;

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
public class ProductionContractAmount {

    @Column(name = "total_amount_with_tax", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmountWithTax = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    public static ProductionContractAmount empty() {
        return new ProductionContractAmount();
    }

    public static ProductionContractAmount create(BigDecimal totalAmountWithTax, BigDecimal taxRate) {
        ProductionContractAmount amount = new ProductionContractAmount();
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
