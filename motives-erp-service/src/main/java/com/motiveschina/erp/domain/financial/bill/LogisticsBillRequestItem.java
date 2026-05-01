package com.motiveschina.erp.domain.financial.bill;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "logistics_bill_request_item")
@Getter
@Setter
@FieldNameConstants
public class LogisticsBillRequestItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_bill_request_id")
    private LogisticsBillRequest logisticsBillRequest;

    @Column(name = "dept_id")
    private Long deptId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    @Column(name = "waybill_no", length = 64)
    private String waybillNo;

    // 发件日期
    @Column(name = "send_date", length = 32)
    private String sendDate;

    @Column(name = "origin", length = 128)
    private String origin;

    @Column(name = "destination", length = 128)
    private String destination;

    // 发件人
    @Column(name = "sender", length = 64)
    private String sender;

    // 收件人
    @Column(name = "receiver", length = 64)
    private String receiver;

    @Column(name = "charge_weight", length = 32)
    private String chargeWeight;

    @Column(name = "actual_weight", length = 32)
    private String actualWeight;

    @Column(name = "volume", length = 32)
    private String volume;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "fee_type", length = 64)
    private String feeType;

    // 经手人
    @Column(name = "handler", length = 64)
    private String handler;

    // 账号
    @Column(name = "account_no", length = 64)
    private String accountNo;

    // 产品名称
    @Column(name = "product_name", length = 128)
    private String productName;

    // 发件人参考信息
    @Column(name = "sender_reference", length = 128)
    private String senderReference;

    // 发件公司
    @Column(name = "sender_company", length = 128)
    private String senderCompany;

    // 收件公司
    @Column(name = "receiver_company", length = 128)
    private String receiverCompany;

    // 运费
    @Column(name = "freight_amount")
    private BigDecimal freightAmount;

    // 偏远地区取件费/派送费
    @Column(name = "remote_fee")
    private BigDecimal remoteFee;

    // 超规格货件附加费
    @Column(name = "oversize_fee")
    private BigDecimal oversizeFee;

    // 其他费用
    @Column(name = "other_fee")
    private BigDecimal otherFee;

    @Column(name = "settle_amount")
    private BigDecimal settleAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32)
    private LogisticsBillRequestItemStatus status;
}
