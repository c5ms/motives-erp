package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequest;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "payment_request_logistics_dept")
@Getter
@Setter
@FieldNameConstants
public class PaymentRequestLogisticsDept extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_bill_request_dept_id")
    private LogisticsBillRequestDept logisticsBillRequestDept;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_bill_request_id")
    private LogisticsBillRequest logisticsBillRequest;

    @Column(name = "dept_id")
    private Long deptId;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount;
}
