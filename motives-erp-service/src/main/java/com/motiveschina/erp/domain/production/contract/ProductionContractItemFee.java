package com.motiveschina.erp.domain.production.contract;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "production_contract_item_fee")
@Getter
@Setter
@FieldNameConstants
public class ProductionContractItemFee extends AbstractDomainRoot {

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_contract_item_id", nullable = false)
    private ProductionContractItem productionContractItem;

    @Column(name = "fee_type", length = 50)
    private String feeType;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "remark", length = 500)
    private String remark;

}
