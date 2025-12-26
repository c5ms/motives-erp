package com.motiveschina.erp.domain.purchase;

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
public class PurchaseContractFee {

    /**
     * 含税总金额
     */
    @Column(name = "total_amount_with_tax", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmountWithTax = BigDecimal.ZERO;

    /**
     * 不含税总金额
     */
    @Column(name = "total_amount", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 税额
     */
    @Column(name = "tax_amount", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxAmount = BigDecimal.ZERO;



    public static PurchaseContractFee empty() {
        return new PurchaseContractFee();
    }

    public void calculateTotalAmountWithTax(BigDecimal totalAmount, BigDecimal taxRate) {
        this.totalAmount = totalAmount;
        this.calculateTaxAmount(taxRate);
        this.totalAmountWithTax = this.totalAmount.add(this.taxAmount);
    }

    public void calculateTaxAmount(BigDecimal taxRate) {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) <= 0){
            return;
        }
        this.taxAmount = this.totalAmount.multiply(taxRate).divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    public void calculateFromTotalAmountWithTax(BigDecimal totalAmountWithTax, BigDecimal taxRate) {
        this.totalAmountWithTax = totalAmountWithTax;
        if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            this.totalAmount = totalAmountWithTax.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            this.taxAmount = totalAmountWithTax.subtract(this.totalAmount);
        } else {
            this.totalAmount = totalAmountWithTax;
            this.taxAmount = BigDecimal.ZERO;
        }
    }
}
