package com.motiveschina.erp.domain.financial.bill;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "logistics_bill_request_entry")
@Getter
@Setter
@FieldNameConstants
public class LogisticsBillRequestEntry extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_bill_request_id")
    private LogisticsBillRequest logisticsBillRequest;

    //部门ID
    @Column(name = "dept_id")
    private Long deptId;

    //客户ID
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    //类型枚举  运费 税金
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 32)
    private LogisticsBillRequestEntryType type;

    //金额
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount;

    //数量
    @Column(name = "quantity")
    private Integer quantity;
}
