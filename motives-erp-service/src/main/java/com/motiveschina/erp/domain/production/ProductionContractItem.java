package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "production_contract_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionContractItem extends AbstractDomainRoot {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private ProductionContract contract;

    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    public ProductionContractItem withContract(ProductionContract contract) {
        this.contract = contract;
        return this;
    }

    public ProductionContractItem withScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
        return this;
    }

    public ProductionContractItem withUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.tidy();
        return this;
    }

    public ProductionContractItem withCurrency(String currency) {
        this.currency = currency;
        return this;
    }

    public ProductionContractItem withQuantity(BigDecimal quantity) {
        this.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        this.tidy();
        return this;
    }

    public void tidy() {
        if (this.unitPrice == null || this.quantity == null || this.quantity.compareTo(BigDecimal.ZERO) == 0) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        this.totalAmount = this.unitPrice.multiply(this.quantity)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
