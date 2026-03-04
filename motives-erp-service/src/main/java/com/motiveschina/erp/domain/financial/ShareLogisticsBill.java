package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "share_logistics_bill")
@Getter
@Setter
@FieldNameConstants
public class ShareLogisticsBill extends AbstractDomainRoot {

    //共享账单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "share_bill_request_id")
    private ShareBillRequest shareBillRequest;

    /**
     * 部门
     */
    @Column(name = "dept_id" )
    private Long deptId;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 物流公司
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    /**
     * 运单号
     */
    @Column(name = "waybill_no", length = 64)
    private String waybillNo;

    /**
     * 业务日期
     */
    @Column(name = "business_date", length = 32)
    private String businessDate;

    /**
     * 发货地
     */
    @Column(name = "origin", length = 128)
    private String origin;

    /**
     * 目的地
     */
    @Column(name = "destination", length = 128)
    private String destination;

    /**
     * 寄件人
     */
    @Column(name = "sender", length = 64)
    private String sender;

    /**
     * 收件人
     */
    @Column(name = "receiver", length = 64)
    private String receiver;

    /**
     * 计费重量
     */
    @Column(name = "charge_weight", length = 32)
    private String chargeWeight;

    /**
     * 实际重量
     */
    @Column(name = "actual_weight", length = 32)
    private String actualWeight;

    /**
     * 体积
     */
    @Column(name = "volume", length = 32)
    private String volume;

    /**
     * 数量
     */
    @Column(name = "quantity")
    private Integer quantity;

    /**
     * 费用类型/账单类型（可能存在税金）
     */
    @Column(name = "fee_type", length = 64)
    private String feeType;

    /**
     * 原始金额
     */
    @Column(name = "original_amount")
    private BigDecimal originalAmount;

    /**
     * 折扣/促销金额
     */
    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    /**
     * 结算金额
     */
    @Column(name = "settle_amount")
    private BigDecimal settleAmount;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32)
    private ShareLogisticsBillStatus status;

}
