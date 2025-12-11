package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "bill")
@Getter
@Setter
@FieldNameConstants
public class Bill extends AbstractDomainRoot {


    /**
     * 编号
     */
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 合同ID
     */
    @Column(name = "contract_id")
    private Long contractId;

    /**
     * 业务类型（加工结算账单、面料结算账单、辅料结算账单、船务结算账单）
     */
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
     * 申请结算中的金额
     */
   @Column(name = "pending_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingAmount = BigDecimal.ZERO;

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

    //合同PO SKC明细
    private BillItem item;



  //一个合同也可能生成多个结算单（各种明细需要保存下来。）
  //费用登记也有一个，挂在po上的。

 //单子完成了候补费用 考虑 成本分析  增加了其他费用 增加一条，可以申请结算，如果减少了一条呢？
}
