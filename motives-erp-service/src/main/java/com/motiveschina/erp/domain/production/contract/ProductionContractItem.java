package com.motiveschina.erp.domain.production.contract;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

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

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 0;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "productionContractItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionContractItemFee> fees = new ArrayList<>();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    public void tidy() {
        if (this.unitPrice == null || this.quantity == null || this.quantity == 0) {
            this.totalAmount = BigDecimal.ZERO;
        } else {
            this.totalAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity))
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }

        this.extraAmount = this.fees.stream()
            .map(ProductionContractItemFee::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
