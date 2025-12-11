package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_payment")
@Getter
@Setter
@FieldNameConstants
public class SettlementPayment extends AbstractDomainRoot {


    /**
     * 支付单编号
     */
    @Column(name = "settlement_no", unique = true, length = 50)
    private No no;

    /**
     * 银行单号
     */
    @Column(name = "bank_no", length = 50)
    private String bankNo;


    /**
     * 付款人信息
     */
    @Embedded
    private  PayerInfo payerInfo;

    /**
     * 收款人信息
     */
    @Embedded
    private PayeeInfo payeeInfo;

    /**
     * 总金额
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
     * 支付状态 （考虑退票情况）
     */
    @Column(name = "status", length = 20)
    private PurchaseSettlementPayStatus status;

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
