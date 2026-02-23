package com.motiveschina.erp.domain.shared.model;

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
<<<<<<<< HEAD:motives-erp-service/src/main/java/com/motiveschina/erp/domain/shared/model/ContractAmount.java
public class ContractAmount {
========
public final class MaterialPurchaseAmount {
>>>>>>>> origin/master:motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/contract/MaterialPurchaseAmount.java

    @Column(name = "total_amount_with_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmountWithTax = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxAmount = BigDecimal.ZERO;

<<<<<<<< HEAD:motives-erp-service/src/main/java/com/motiveschina/erp/domain/shared/model/ContractAmount.java
    public static ContractAmount empty() {
        return new ContractAmount();
    }

    public static ContractAmount create(BigDecimal totalAmountWithTax, BigDecimal taxRate) {
        ContractAmount amount = new ContractAmount();
========
    public static MaterialPurchaseAmount empty() {
        return new MaterialPurchaseAmount();
    }

    public static MaterialPurchaseAmount create(BigDecimal totalAmountWithTax, BigDecimal taxRate) {
        var amount = new MaterialPurchaseAmount();
>>>>>>>> origin/master:motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/contract/MaterialPurchaseAmount.java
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
