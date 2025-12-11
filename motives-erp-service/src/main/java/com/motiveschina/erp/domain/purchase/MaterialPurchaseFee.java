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
public class MaterialPurchaseFee {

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

    /**
     * 价税合计
     */
    @Column(name = "total_fee", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalFee = BigDecimal.ZERO;


    public static MaterialPurchaseFee empty() {
        return new MaterialPurchaseFee();
    }

    public void calculateTotalFee(BigDecimal totalAmount, BigDecimal taxRate) {
        this.totalAmount = totalAmount;
        this.calculateTaxAmount(taxRate);
        this.totalFee = this.totalAmount.add(this.taxAmount);
    }

    public void calculateTaxAmount(BigDecimal taxRate) {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) <= 0){
            return;
        }
        this.taxAmount = this.totalAmount.multiply(taxRate).divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
