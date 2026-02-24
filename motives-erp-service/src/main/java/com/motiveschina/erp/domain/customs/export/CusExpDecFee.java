package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "cus_exp_dec_fee")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CusExpDecFee extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "cus_exp_dec_id")
    private CusExpDec cusExpDec;

    @Column(name = "fee_type")
    private String feeType;

    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    @Column(name = "remark")
    private String remark;

}
