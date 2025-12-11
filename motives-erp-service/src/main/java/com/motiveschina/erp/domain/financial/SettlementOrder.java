package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlement_order")
@Getter
@Setter
@FieldNameConstants
public class SettlementOrder extends AbstractDomainRoot {

    /**
     * 结算单编号
     */
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 待结算项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

    /**
     * 支付单ID
     */
    @Column(name = "settlement_order_payment_id")
    private Long paymentId;

    /**
     * 结算业务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private SettlementBizType type;

    /**
     * 付款阶段 (如预付、到货款、尾款等)
     */
    @Column(name = "payment_stage", length = 20)
    private String paymentStage;

    /**
     * 付款人信息
     */
    @Embedded
    private SettlementOrderPayer payer;

    /**
     * 收款人信息
     */
    @Embedded
    private SettlementOrderPayee payee;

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
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SettlementOrderStatus status = SettlementOrderStatus.UNPAID;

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
