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
@Table(name = "purchase_settlement")
@Getter
@Setter
@FieldNameConstants
public class purchaseSettlement extends AbstractDomainRoot {


    /**
     * 结算单编号
     */
    @Column(name = "settlement_no", unique = true, length = 50)
    private No no;


    /**
     * 待结算账单ID
     */
    @Column(name = "bill_id")
    private Long billId;


    /**
     * 支付单ID
     */
    @Column(name = "settlement_payment_id")
    private Long settlementPaymentId;


    /**
     * 业务类型（加工结算、面料结算、辅料结算、船务结算）
     */
    //todo （考虑预付、尾款一些么 备注可以？？）
    @Column(name = "settle_type", length = 20)
    private PurchaseSettlementType settleType;


    /**
     * 总金额
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 已付金额
     */
    @Column(name = "paid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * 未付金额
     */
    @Column(name = "unpaid_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unpaidAmount = BigDecimal.ZERO;

    /**
     * 付款中金额
     */
    @Column(name = "paying_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal payingAmount = BigDecimal.ZERO;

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
     * 状态 (未结算、部分结算、已结算)
     */
    @Column(name = "status", length = 20)
    private PurchaseSettlementStatus status;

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


    //合同生成结算单  多个合同可能生成一个结算单，按收款公司分组，一个合同也可能生成多个结算单（各种明细需要保存下来。）
    //发票信息 ,加工也有合同，建议 结算都是跟着合同走的。

    // 费用申请--  调放样、样品加工费  成品采购？？
        //单子完成了候补费用 考虑 成本分析  增加了其他费用 增加一条，可以申请结算，如果减少了一条呢？
}
