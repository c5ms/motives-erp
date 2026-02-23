package com.motiveschina.erp.domain.develop.order;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sample_order_charge")
@Getter
@Setter
@FieldNameConstants
public class SampleOrderCharge extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    // 业务字典 FeeType
    @Column(name = "fee_type", length = 100)
    private String feeType;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount;

    @Column(name = "remark", length = 500)
    private String remark;
}
