package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.PayeeType;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 其他费用单据
 * 
 * 用于登记主线业务以外的各类费用，如杂项费用、额外支出等。
 * 支持多种收款方类型：供应商、加工厂、客户、货代、第三方公司。
 * 
 * 状态流转：DRAFT（草稿）→ SUBMITTED（已提交）
 * 
 * 业务规则：
 * - 金额必须大于 0
 * - 草稿状态可修改、删除
 * - 已提交状态不可修改、删除
 * - 收款方类型决定具体收款方字段的使用
 */
@Entity
@Table(name = "bill_fee")
@Getter
@Setter
@FieldNameConstants
public class OtherFeeBill extends AbstractDomainRoot {

    /**
     * 单据编号
     * 系统自动生成，格式为 FEE-YYYYMMDD-NNNN
     */
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    /**
     * 单据日期
     * 用于费用归属期间，通常为费用发生日期或入账日期
     */
    @Column(name = "bill_date", length = 32)
    private String billDate;

    /**
     * 费用类型
     * 来自字典 FeeType，如：运费、保险费、佣金等
     */
    @Column(name = "fee_type", length = 32)
    private String feeType;

    /**
     * 费用金额
     * 必须大于 0，支持多币种
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 币种
     * 来自字典 Currency，如：CNY、USD、EUR 等
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 大货订单ID
     * 可选关联，用于费用归属到具体订单便于成本核算
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 业务人员ID
     * 来自钉钉用户，用于费用责任归属和审批流转
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 业务部门ID
     * 根据业务人员自动带出，用于部门成本统计
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 付款方公司
     * 即公司抬头，费用由该公司支付
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_company_id")
    private Company payerCompany;

    /**
     * 收款方类型
     * 决定使用哪个收款方字段：SUPPLIER→供应商, FACTORY→加工厂等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payee_type", length = 32)
    private PayeeType payeeType;

    /**
     * 供应商（收款方）
     * 当 payeeType = SUPPLIER 时使用
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /**
     * 加工厂（收款方）
     * 当 payeeType = FACTORY 时使用
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 客户（收款方）
     * 当 payeeType = CUSTOMER 时使用，如客户退款场景
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 货代（收款方）
     * 当 payeeType = FORWARDER 时使用，如物流杂费
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    /**
     * 第三方公司（收款方）
     * 当 payeeType = THIRD_COMPANY 时使用，如外包服务费
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_party_company_id")
    private ThirdCompany thirdPartyCompany;

    /**
     * 备注
     * 用于记录费用说明、用途等信息
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 状态
     * DRAFT→草稿可编辑，SUBMITTED→已提交不可修改
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private OtherFeeBillStatus status = OtherFeeBillStatus.DRAFT;
}