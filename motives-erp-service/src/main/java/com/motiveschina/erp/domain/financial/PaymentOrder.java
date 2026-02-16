package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlement_order_payment")
@Getter
@Setter
@FieldNameConstants
public class PaymentOrder extends AbstractDomainRoot {

    /**
     * 支付单编号
     */
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    /**
     * 银行单号
     */
    @Column(name = "bank_no", length = 50)
    private String bankNo;

    /**
     * 付款人信息
     */
    @Embedded
    private SettlementRequestOrderPayer payerInfo;

    /**
     * 收款人信息
     */
    @Embedded
    private SettlementRequestOrderPayee payeeInfo;

    /**
     * 金额
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 付款币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 结汇方式（如 电汇TT、信用证LC”）
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 支付状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SettlementRequestOrderPaymentStatus status;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 完成时间
     */
    @Column(name = "complete_time")
    private LocalDateTime completeTime;

}
