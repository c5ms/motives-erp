package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "production_contract_item")
@Getter
@Setter
@FieldNameConstants
public class ProductionContractItem extends AbstractDomainRoot {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private ProductionContract contract;

    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    public void tidy() {
        if (this.unitPrice == null || this.quantity == null || this.quantity.compareTo(BigDecimal.ZERO) == 0) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        this.totalAmount = this.unitPrice.multiply(this.quantity)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
