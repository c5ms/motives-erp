package com.motiveschina.erp.domain.financial.otherfee;

import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 其他费用
 * 定位：领域层核心实体
 * 职责：费用信息存储、状态管理
 */
@Entity
@Table(name = "other_fee")
@Getter
@Setter
@FieldNameConstants
public class OtherFee extends AbstractDomainRoot {

    // 系统生成 唯一标识
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 用户输入 费用归属日期
    @Column(name = "bill_date", length = 32)
    private String billDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 32)
    private FeeType feeType;

    // 用户输入 必须>0
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    // 用户选择 来自字典Currency
    @Column(name = "currency", length = 20)
    private String currency;

    // 用户关联 可选 用于成本归属
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 用户选择 关联类型（关联大货/关联客户）
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_relation_type", length = 32)
    private FeeRelationType feeRelationType;

    // 归属客户ID 直接存储，不做关联查询
    @Column(name = "owned_customer_id")
    private Long ownedCustomerId;

    // 用户选择 业务人员
    @Column(name = "user_id")
    private Long userId;

    // 系统带出 根据userId自动获取
    @Column(name = "dept_id")
    private Long deptId;

    // 系统带出 根据userId自动获取部门名称
    @Column(name = "dept_name", length = 100)
    private String deptName;

    // 用户选择 付款方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_company_id")
    private Company payerCompany;

    // 用户选择 决定收款方字段
    @Enumerated(EnumType.STRING)
    @Column(name = "payee_type", length = 32)
    private PayeeType payeeType;

    // 系统填充 当payeeType=SUPPLIER
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 系统填充 当payeeType=FACTORY
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    // 系统填充 当payeeType=CUSTOMER
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 系统填充 当payeeType=FORWARDER
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    // 系统填充 当payeeType=THIRD_COMPANY
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_party_company_id")
    private ThirdCompany thirdPartyCompany;

    // 用户输入 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private OtherFeeStatus status = OtherFeeStatus.DRAFT;

    // 付款申请关联
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    // 是否已付款
    @Column(name = "is_paid")
    private Boolean isPaid = false;

    // 成本计入状态
    @Enumerated(EnumType.STRING)
    @Column(name = "cost_status", length = 20)
    private OtherFeeCostStatus costStatus;

    // 关联成本单ID
    @Column(name = "cost_id")
    private Long costId;

    // 关联采购结算单ID
    @Column(name = "purchase_settlement_id")
    private Long purchaseSettlementId;

    // 关联加工费结算单ID
    @Column(name = "production_settlement_id")
    private Long productionSettlementId;

    // 关联结算类型
    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_type", length = 32)
    private SettlementType settlementType;

    // 关联状态
    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_fee_status", length = 32)
    private OtherFeeSettlementFeeStatus settlementFeeStatus = OtherFeeSettlementFeeStatus.NOT_ASSOCIATED;

    // 已付款费用关联扣除金额
    @Column(name = "settlement_paid_offset_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementPaidOffsetAmount;

    // 已分摊金额（费用分摊到批次/出货单的金额累计）
    @Column(name = "allocated_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmount = BigDecimal.ZERO;

    // 分摊状态
    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_status", length = 20)
    private OtherFeeAllocationStatus allocationStatus = OtherFeeAllocationStatus.UNALLOCATED;

    // 规则：结算生效时，费用状态从 ASSOCIATED_PENDING 转换为 ASSOCIATED_EFFECTIVE
    public void markSettlementEffective() {
        AssertionUtils.must(this.settlementFeeStatus == OtherFeeSettlementFeeStatus.ASSOCIATED_PENDING,
            "费用状态不是已关联待生效，无法标记生效");
        this.settlementFeeStatus = OtherFeeSettlementFeeStatus.ASSOCIATED_EFFECTIVE;
    }

    // 规则：撤销结算时，费用状态恢复为 ASSOCIATED_PENDING，保留关联关系
    public void resetSettlementStatus() {
        AssertionUtils.must(
            this.settlementFeeStatus == OtherFeeSettlementFeeStatus.ASSOCIATED_PENDING
                || this.settlementFeeStatus == OtherFeeSettlementFeeStatus.ASSOCIATED_EFFECTIVE,
            "费用状态不正确，无法重置");
        this.settlementFeeStatus = OtherFeeSettlementFeeStatus.ASSOCIATED_PENDING;
        // 撤销时保留关联关系，不清空 purchaseSettlementId / productionSettlementId / settlementType
        this.settlementPaidOffsetAmount = null;
    }

}
